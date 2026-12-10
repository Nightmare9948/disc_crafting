package cn.nightmare9948.disccrafting;

import cn.nightmare9948.disccrafting.component.DiscData;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

/** 自定义数据组件：唱片把自己的曲目信息写在物品上，随身听带着自己的编号。 */
public final class ModComponents {
    private ModComponents() {
    }

    private static final ResourceKey<DataComponentType<?>> DISC_DATA_KEY =
        ResourceKey.create(Registries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath(DiscCrafting.MOD_ID, "disc_data"));
    private static final ResourceKey<DataComponentType<?>> WALKMAN_ID_KEY =
        ResourceKey.create(Registries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath(DiscCrafting.MOD_ID, "walkman_id"));

    public static final DataComponentType<DiscData> DISC_DATA = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        DISC_DATA_KEY,
        DataComponentType.<DiscData>builder()
            .persistent(DiscData.CODEC)
            .networkSynchronized(DiscData.PACKET_CODEC)
            .build()
    );

    /**
     * 一台随身听自己的编号：世界上每一台随身听都有独立的一份设置（曲目库、音量、进度）。
     * 编号由服务端在物品第一次进背包时写上去，随物品一起存档、一起同步到客户端，
     * 所以摆在箱子里的那台和手里那台不会串味。
     */
    public static final DataComponentType<String> WALKMAN_ID = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        WALKMAN_ID_KEY,
        DataComponentType.<String>builder()
            .persistent(Codec.STRING)
            .networkSynchronized(StreamCodec.of(
                (buf, value) -> buf.writeUtf(value, 64),
                buf -> buf.readUtf(64)))
            .build()
    );

    public static void register() {
        // 静态字段已经完成注册，这里只是让初始化顺序更明确。
    }
}
