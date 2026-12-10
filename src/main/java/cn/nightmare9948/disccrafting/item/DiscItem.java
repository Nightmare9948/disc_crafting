package cn.nightmare9948.disccrafting.item;

import cn.nightmare9948.disccrafting.Lang;
import cn.nightmare9948.disccrafting.ModComponents;
import cn.nightmare9948.disccrafting.component.DiscData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** 自制唱片：名字、图标、曲目都写在物品数据里，背包/手持/掉落物显示同一套。 */
public class DiscItem extends Item {
    public DiscItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Lang.itemName("item.disc_crafting.disc", super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        DiscData data = stack.get(ModComponents.DISC_DATA);
        if (data != null) {
            tooltip.accept(Lang.t("tooltip.disc_crafting.length", data.lengthText()).withStyle(ChatFormatting.GRAY));
            tooltip.accept(Lang.t("tooltip.disc_crafting.put_in_jukebox").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.accept(Lang.t("tooltip.disc_crafting.empty").withStyle(ChatFormatting.DARK_GRAY));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
