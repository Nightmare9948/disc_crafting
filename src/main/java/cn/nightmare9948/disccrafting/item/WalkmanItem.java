package cn.nightmare9948.disccrafting.item;

import cn.nightmare9948.disccrafting.ClientBridge;
import cn.nightmare9948.disccrafting.Lang;
import cn.nightmare9948.disccrafting.ModComponents;
import cn.nightmare9948.disccrafting.ModEntities;
import cn.nightmare9948.disccrafting.component.DiscSource;
import cn.nightmare9948.disccrafting.entity.WalkmanEntity;
import cn.nightmare9948.disccrafting.util.HandScan;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * 随身听：一只手拿它、另一只手拿唱片（自制唱片或原版唱片都行）才能放歌。
 * 右键方块 = 把它放到地上；右键地上那一台随身听 = 打开那一台自己的控制界面。
 *
 * 放下的两种拿法：
 * 另一只手拿着唱片 —— 放下的那台放唱片上的那一首（老规矩）；
 * 另一只手空着 —— 也能放，曲目和所有设置直接照抄手里这台随身听（放下时是停着的）。
 *
 * 每一台随身听都带着自己的编号：曲目库、音量、单曲循环、播放进度都按编号分开存，
 * 背包里放两支也不会互相串味。
 *
 * 跟唱片机有关的规矩（两个动作不能在同一击里同时发生）：
 * 站着右键唱片机、另一只手拿着唱片 = 只把唱片放进去，随身听不放上去；
 * 蹲下 / 游泳右键唱片机 = 只把随身听放上去，唱片不进去。
 * 另外随身听不能直接放在水里。
 */
public class WalkmanItem extends Item {
    public WalkmanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        InteractionHand walkmanHand = HandScan.walkmanHand(player);
        if (walkmanHand == null) {
            return InteractionResult.PASS;
        }
        // 另一只手拿着唱片 —— 放下后放这张唱片；空着 —— 放下后照抄手里这台
        DiscSource source = HandScan.heldSource(player);
        boolean withDisc = source != null && !source.isEmpty();
        InteractionHand otherHand = HandScan.otherHand(walkmanHand);
        boolean otherEmpty = otherHand != null && player.getItemInHand(otherHand).isEmpty();
        if (!withDisc && !otherEmpty) {
            // 另一只手拿着别的、又不是唱片：说清楚缺什么，别让玩家以为右键坏了
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Lang.t("message.disc_crafting.need_disc")
                    .withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.PASS;
        }
        BlockPos clicked = context.getClickedPos();
        // 站着、另一只手拿着唱片对着唱片机：这一下手归唱片，随身听老老实实待在手上
        if (withDisc && level.getBlockState(clicked).is(Blocks.JUKEBOX)
            && !HandScan.crouchedOrSwimming(player)) {
            return InteractionResult.PASS;
        }
        // 优先放在点的那块方块顶上；顶上有东西就放到点的那一面旁边
        BlockPos pos = clicked.above();
        if (!level.getBlockState(pos).isAir()) {
            pos = clicked.relative(context.getClickedFace());
        }
        if (isWater(level, pos)) {
            // 随身听不能泡在水里：说清楚原因，别让玩家以为按键坏了
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Lang.t("message.disc_crafting.no_water")
                    .withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.FAIL;
        }
        if (!level.getBlockState(pos).isAir()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            // 客户端先记下“这个位置刚放下随身听”，等实体同步过来把播放列表整份交给它；
            // 空手放的还要连曲目和播放状态一起继承
            ClientBridge.onWalkmanPlaced(pos, !withDisc);
            return InteractionResult.SUCCESS;
        }
        WalkmanEntity entity = ModEntities.WALKMAN.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (entity == null) {
            return InteractionResult.PASS;
        }
        // 拿着唱片放的：放唱片上那一首，立刻出声；
        // 空手放的：曲目和播放状态等客户端继承快照到了再补上（服务端不知道本机曲库）
        entity.setTrackId(withDisc ? source.trackId() : "");
        entity.setSongId(withDisc ? source.songId() : "");
        entity.setPlaying(withDisc);
        entity.snapTo(pos.getX() + 0.5, pos.getY() + 0.02, pos.getZ() + 0.5, player.getYRot(1.0f) + 180.0f, 0.0f);
        level.addFreshEntity(entity);
        context.getItemInHand().consume(1, player);
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0f, 0.8f);
        return InteractionResult.SUCCESS;
    }

    /**
     * 每一台随身听都要有自己的编号。服务端在它第一次进背包时写上去，之后跟着物品一起
     * 存档、一起同步给客户端；玩家那边就按这个编号读写这台自己的设置。
     */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        String id = stack.get(ModComponents.WALKMAN_ID);
        if (id == null || id.isEmpty()) {
            stack.set(ModComponents.WALKMAN_ID, UUID.randomUUID().toString());
        }
    }

    private static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Lang.itemName("item.disc_crafting.walkman", super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Lang.t("tooltip.disc_crafting.walkman.play").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Lang.t("tooltip.disc_crafting.walkman.place").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Lang.t("tooltip.disc_crafting.walkman.volume").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Lang.t("tooltip.disc_crafting.walkman.inherit").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
