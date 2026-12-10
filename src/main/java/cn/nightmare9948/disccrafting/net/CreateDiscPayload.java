package cn.nightmare9948.disccrafting.net;

import cn.nightmare9948.disccrafting.DiscCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * 客户端 -> 服务端：告诉服务器“帮我生成这张唱片”。
 * 音频本身只在客户端，所以物品的曲目编号由玩家电脑提供。
 */
public record CreateDiscPayload(String trackId, String title, int icon, int durationMs) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CreateDiscPayload> ID =
        new CustomPacketPayload.Type<>(DiscCrafting.id("create_disc"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CreateDiscPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeUtf(payload.trackId(), 128);
            buf.writeUtf(payload.title(), 64);
            buf.writeVarInt(payload.icon());
            buf.writeVarInt(payload.durationMs());
        },
        buf -> new CreateDiscPayload(buf.readUtf(128), buf.readUtf(64), buf.readVarInt(), buf.readVarInt())
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
