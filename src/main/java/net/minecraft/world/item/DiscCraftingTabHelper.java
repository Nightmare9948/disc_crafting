package net.minecraft.world.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.ResourceKey;

import java.util.List;

/**
 * 26.2 的 {@code CreativeModeTab.Output} 在类文件里被标成“protected”，
 * 包外的 lambda 直接写参数类型会编译不过，所以把它放在同一个包里绕过去。
 * 功能上就是一个“把这几件物品塞进创造模式分类”的小工具。
 */
public final class DiscCraftingTabHelper {
    private DiscCraftingTabHelper() {
    }

    /** 给自己新建的分类填内容。这里收的是物品本身，ItemStack 等清单真正生成时再造。 */
    public static CreativeModeTab.Builder fill(CreativeModeTab.Builder builder, List<Item> items) {
        builder.displayItems((parameters, output) -> {
            for (Item item : items) {
                output.accept(new ItemStack(item));
            }
        });
        return builder;
    }

    /** 往原版已有的分类里追加内容。 */
    public static void append(ResourceKey<CreativeModeTab> key, List<Item> items) {
        CreativeModeTabEvents.modifyOutputEvent(key).register(output -> {
            for (Item item : items) {
                output.accept(new ItemStack(item));
            }
        });
    }
}
