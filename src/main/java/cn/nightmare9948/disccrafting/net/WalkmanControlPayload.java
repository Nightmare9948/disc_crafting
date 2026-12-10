package cn.nightmare9948.disccrafting.net;

import cn.nightmare9948.disccrafting.DiscCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * 客户端 -> 服务端：调整“放在地上的随身听”的播放状态、音量与单曲循环，
 * 顺便把本机记着的曲目编号一起交给服务端。
 *
 * 曲目编号只对玩家自己的电脑有意义（音频在玩家硬盘上），服务端本来不知道；
 * 空手放置时继承过来的那一首得靠这个包才存得住，重进世界也还在。
 */
public record WalkmanControlPayload(int entityId, boolean playing, float volume, boolean loop,
                                    String trackId, String songId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WalkmanControlPayload> ID =
        new CustomPacketPayload.Type<>(DiscCrafting.id("walkman_control"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WalkmanControlPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeVarInt(payload.entityId());
            buf.writeBoolean(payload.playing());
            buf.writeFloat(payload.volume());
            buf.writeBoolean(payload.loop());
            buf.writeUtf(payload.trackId() == null ? "" : payload.trackId(), 128);
            buf.writeUtf(payload.songId() == null ? "" : payload.songId(), 128);
        },
        buf -> new WalkmanControlPayload(buf.readVarInt(), buf.readBoolean(),
            buf.readFloat(), buf.readBoolean(), buf.readUtf(128), buf.readUtf(128))
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
