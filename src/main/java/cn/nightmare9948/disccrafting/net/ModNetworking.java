package cn.nightmare9948.disccrafting.net;

import cn.nightmare9948.disccrafting.ModComponents;
import cn.nightmare9948.disccrafting.ModItems;
import cn.nightmare9948.disccrafting.component.DiscData;
import cn.nightmare9948.disccrafting.entity.WalkmanEntity;
import cn.nightmare9948.disccrafting.util.HandScan;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.List;

/** 网络包注册与服务器端处理。 */
public final class ModNetworking {
    private ModNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(CreateDiscPayload.ID, CreateDiscPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CreateDiscPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> createDisc(player, payload));
        });

        PayloadTypeRegistry.serverboundPlay().register(WalkmanControlPayload.ID, WalkmanControlPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(WalkmanControlPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> controlWalkman(player, payload));
        });
    }

    private static void createDisc(ServerPlayer player, CreateDiscPayload payload) {
        String trackId = cut(payload.trackId(), 128);
        if (trackId.isEmpty()) {
            return;
        }
        String title = payload.title() == null ? "" : payload.title().strip();
        if (title.isEmpty()) {
            title = "新唱片";
        }
        title = cut(title, 32);
        int icon = Mth.clamp(payload.icon(), 1, 8);
        int duration = Mth.clamp(payload.durationMs(), 0, 3_600_000);

        // 生存模式：手里必须有一张空唱片，做一张扣一张。创造模式随便做。
        if (!player.isCreative()) {
            InteractionHand emptyHand = HandScan.emptyDiscHand(player);
            if (emptyHand == null) {
                player.sendSystemMessage(Component.translatable("message.disc_crafting.need_empty_disc")
                    .withStyle(ChatFormatting.YELLOW), true);
                return;
            }
            player.getItemInHand(emptyHand).shrink(1);
        }

        ItemStack stack = new ItemStack(ModItems.DISC);
        stack.set(ModComponents.DISC_DATA, new DiscData(trackId, title, icon, duration));
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
            new CustomModelData(List.of((float) icon), List.of(), List.of(), List.of()));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(title)
            .setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.AQUA)));
        player.getInventory().placeItemBackInInventory(stack);
        player.sendSystemMessage(Component.translatable("message.disc_crafting.made", title)
            .withStyle(ChatFormatting.AQUA), true);
    }

    /** 地上的随身听：改播放状态、音量与单曲循环。只在玩家离得近时接受，防止隔着半张地图乱点。 */
    private static void controlWalkman(ServerPlayer player, WalkmanControlPayload payload) {
        Entity entity = player.level().getEntity(payload.entityId());
        if (!(entity instanceof WalkmanEntity walkman) || !walkman.isAlive()) {
            return;
        }
        if (walkman.distanceToSqr(player) > 64.0) {
            return;
        }
        float volume = payload.volume();
        if (!Float.isFinite(volume)) {
            return;
        }
        walkman.setVolume(Mth.clamp(volume, 0.0f, 2.0f));
        walkman.setPlaying(payload.playing());
        walkman.setLooping(payload.loop());
        // 客户端记着的曲目：空着就表示“这条我不管”，别把服务端已有的唱片曲目擦掉
        String trackId = cut(payload.trackId(), 128);
        if (!trackId.isEmpty()) {
            walkman.setTrackId(trackId);
        }
        String songId = cut(payload.songId(), 128);
        if (!songId.isEmpty()) {
            walkman.setSongId(songId);
        }
    }

    private static String cut(String value, int max) {
        if (value == null) {
            return "";
        }
        String trimmed = value.strip();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}
