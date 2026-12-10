package cn.nightmare9948.disccrafting;

import cn.nightmare9948.disccrafting.item.DiscItem;
import cn.nightmare9948.disccrafting.item.WalkmanItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiscCraftingTabHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.List;

/** 物品注册：自制唱片 + 空唱片 + 随身听。 */
public final class ModItems {
    private ModItems() {
    }

    private static final ResourceKey<Item> DISC_KEY = ResourceKey.create(Registries.ITEM, DiscCrafting.id("disc"));
    private static final ResourceKey<Item> EMPTY_DISC_KEY = ResourceKey.create(Registries.ITEM, DiscCrafting.id("empty_disc"));
    private static final ResourceKey<Item> WALKMAN_KEY = ResourceKey.create(Registries.ITEM, DiscCrafting.id("walkman"));

    public static final Item DISC = Registry.register(
        BuiltInRegistries.ITEM,
        DISC_KEY,
        new DiscItem(new Item.Properties().setId(DISC_KEY).stacksTo(1).rarity(Rarity.UNCOMMON))
    );

    /** 空唱片：生存模式做唱片的“原料”，本身不能播放。 */
    public static final Item EMPTY_DISC = Registry.register(
        BuiltInRegistries.ITEM,
        EMPTY_DISC_KEY,
        new Item(new Item.Properties().setId(EMPTY_DISC_KEY).stacksTo(16)) {
            @Override
            public Component getName(ItemStack stack) {
                return Lang.itemName("item.disc_crafting.empty_disc", super.getName(stack));
            }
        }
    );

    public static final Item WALKMAN = Registry.register(
        BuiltInRegistries.ITEM,
        WALKMAN_KEY,
        new WalkmanItem(new Item.Properties().setId(WALKMAN_KEY).stacksTo(1))
    );

    public static final ResourceKey<CreativeModeTab> GROUP_KEY =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, DiscCrafting.id("main"));

    /** 26.2 里原版标签的注册键是私有的，这里按注册名自己拼一份，效果一样。 */
    private static final ResourceKey<CreativeModeTab> TOOLS_TAB =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));
    private static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("ingredients"));

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GROUP_KEY,
            DiscCraftingTabHelper.fill(FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.disc_crafting.main"))
                .icon(() -> new ItemStack(WALKMAN)),
                List.of(WALKMAN, EMPTY_DISC, DISC))
            .build());

        // 原版创造模式分类：随身听放到“工具与使用物品”最后，空唱片放到“原材料”最后。
        DiscCraftingTabHelper.append(TOOLS_TAB, List.of(WALKMAN));
        DiscCraftingTabHelper.append(INGREDIENTS_TAB, List.of(EMPTY_DISC));
    }
}
