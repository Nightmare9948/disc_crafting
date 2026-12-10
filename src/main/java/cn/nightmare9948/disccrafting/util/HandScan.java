package cn.nightmare9948.disccrafting.util;

import cn.nightmare9948.disccrafting.ModComponents;
import cn.nightmare9948.disccrafting.component.DiscData;
import cn.nightmare9948.disccrafting.component.DiscSource;
import cn.nightmare9948.disccrafting.item.DiscItem;
import cn.nightmare9948.disccrafting.item.WalkmanItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

import java.util.Optional;

/**
 * 主手 / 副手扫描：随身听要有另一只手上的唱片才能开播。
 * 唱片既可以是本模组的自制唱片，也可以是原版唱片。
 */
public final class HandScan {
    private HandScan() {
    }

    public static InteractionHand walkmanHand(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof WalkmanItem) {
                return hand;
            }
        }
        return null;
    }

    /**
     * 玩家是不是蹲着、在游泳。
     * 这两种姿态决定右键唱片机时“放唱片”还是“放随身听”，两者只能来一个。
     */
    public static boolean crouchedOrSwimming(Player player) {
        return player.isCrouching() || player.isSwimming();
    }

    /** 这只手上的东西能不能当唱片用（自制唱片或原版唱片）。 */
    public static boolean isRecord(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof DiscItem || stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    /** 另一只手：主手 ↔ 副手。 */
    public static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public static InteractionHand discHand(Player player, InteractionHand exclude) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (hand == exclude) {
                continue;
            }
            if (isRecord(player.getItemInHand(hand))) {
                return hand;
            }
        }
        return null;
    }

    /** 手上（主手或副手）有没有空唱片；有就返回那只手。 */
    public static InteractionHand emptyDiscHand(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() == cn.nightmare9948.disccrafting.ModItems.EMPTY_DISC) {
                return hand;
            }
        }
        return null;
    }

    public static DiscData discData(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof DiscItem)) {
            return null;
        }
        return stack.get(ModComponents.DISC_DATA);
    }

    /**
     * 把一张唱片翻译成“能放什么”。
     * 自制唱片直接给曲目编号；原版唱片查一下曲目表。
     */
    public static DiscSource sourceOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        DiscData data = stack.get(ModComponents.DISC_DATA);
        if (data != null && data.trackId() != null && !data.trackId().isEmpty()) {
            return new DiscSource(data.trackId(), "");
        }
        try {
            Optional<net.minecraft.core.Holder<JukeboxSong>> song = JukeboxSong.fromStack(stack);
            if (song.isPresent()) {
                Optional<ResourceKey<JukeboxSong>> key = song.get().unwrapKey();
                if (key.isPresent()) {
                    return new DiscSource("", key.get().identifier().toString());
                }
            }
        } catch (Throwable throwable) {
            // 原版唱片表查不到就当这张唱片放不了，别把整局游戏弄崩
            cn.nightmare9948.disccrafting.DiscCrafting.LOGGER.debug("查原版唱片曲目失败", throwable);
        }
        return null;
    }

    /** 随身听和唱片同时在手时，返回那张唱片能放什么；否则 null。 */
    public static DiscSource heldSource(Player player) {
        InteractionHand walkman = walkmanHand(player);
        if (walkman == null) {
            return null;
        }
        InteractionHand disc = discHand(player, walkman);
        if (disc == null) {
            return null;
        }
        return sourceOf(player.getItemInHand(disc));
    }
}
