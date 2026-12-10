package cn.nightmare9948.disccrafting.client.gui;

import cn.nightmare9948.disccrafting.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** 八款像素唱片图标之一，做成可点的小方块。 */
public class IconButton extends AbstractWidget {
    private final ItemStack preview;
    private final int index;
    private final IntSupplier selectedIndex;
    private final IntConsumer onSelect;

    public IconButton(int x, int y, int index, IntSupplier selectedIndex, IntConsumer onSelect) {
        super(x, y, 22, 22, Component.translatable("icon.disc_crafting." + index));
        this.index = index;
        this.selectedIndex = selectedIndex;
        this.onSelect = onSelect;
        ItemStack stack = new ItemStack(ModItems.DISC);
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
            new CustomModelData(List.of((float) index), List.of(), List.of(), List.of()));
        this.preview = stack;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean selected = this.selectedIndex.getAsInt() == this.index;
        int x = this.getX();
        int y = this.getY();
        graphics.fill(x, y, x + this.width, y + this.height, selected ? 0xFF3B2F55 : 0xFF1A1A22);
        Gui.inset(graphics, x + 1, y + 1, this.width - 2, this.height - 2);
        graphics.item(this.preview, x + 3, y + 3);
        graphics.outline(x, y, this.width, this.height,
            selected ? 0xFFFFD24A : (this.isHovered() ? 0xFFB7B7C8 : 0xFF4A4A56));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.onSelect.accept(this.index);
        Minecraft client = Minecraft.getInstance();
        this.playDownSound(client.getSoundManager());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
