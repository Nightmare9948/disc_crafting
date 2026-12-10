package cn.nightmare9948.disccrafting;

import cn.nightmare9948.disccrafting.entity.WalkmanEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** 实体类型注册：放置在地上的随身听。 */
public final class ModEntities {
    private ModEntities() {
    }

    private static final ResourceKey<EntityType<?>> WALKMAN_KEY =
        ResourceKey.create(Registries.ENTITY_TYPE, DiscCrafting.id("walkman"));

    public static final EntityType<WalkmanEntity> WALKMAN = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        WALKMAN_KEY,
        EntityType.Builder.<WalkmanEntity>of(WalkmanEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f)
            .clientTrackingRange(64)
            .updateInterval(20)
            .build(WALKMAN_KEY)
    );

    public static void register() {
        // 静态字段已经完成注册。
    }
}
