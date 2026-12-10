package cn.nightmare9948.disccrafting;

import cn.nightmare9948.disccrafting.component.DiscData;
import cn.nightmare9948.disccrafting.item.DiscItem;
import cn.nightmare9948.disccrafting.net.ModNetworking;
import cn.nightmare9948.disccrafting.util.HandScan;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 唱片工艺：主入口。
 * 物品、数据组件、实体与网络包都在这里注册；音频播放全部在客户端完成。
 */
public final class DiscCrafting implements ModInitializer {
    public static final String MOD_ID = "disc_crafting";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.register();
        ModComponents.register();
        ModEntities.register();
        ModNetworking.register();
        UseBlockCallback.EVENT.register(DiscCrafting::onUseBlock);
    }

    /**
     * 拿着自制唱片右键唱片机：把唱片放进去（原版唱片机本身不认识我们的唱片）。
     *
     * 蹲下 / 游泳 / 爬行时不放唱片：那些姿态下右键唱片机是“把这台随身听放上去”，
     * 两个动作不能在同一击里同时发生。
     */
    private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (HandScan.crouchedOrSwimming(player)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof DiscItem)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.JUKEBOX) || state.getValue(JukeboxBlock.HAS_RECORD)) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox) || !jukebox.getTheItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        DiscData data = stack.get(ModComponents.DISC_DATA);
        if (data == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            // 客户端只登记“这张唱片开始放了”，然后交给原版把交互包发给服务端。
            ClientBridge.onJukeboxInsert(pos, data);
            return InteractionResult.PASS;
        }
        jukebox.setTheItem(stack.copyWithCount(1));
        jukebox.setChanged();
        stack.consume(1, player);
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0f, 1.1f);
        return InteractionResult.SUCCESS;
    }
}
