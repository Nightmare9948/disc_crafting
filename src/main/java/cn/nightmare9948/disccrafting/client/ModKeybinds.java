package cn.nightmare9948.disccrafting.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 三个快捷键（都能在“控制-按键绑定”里改）。
 * 播放和“继续播放”合成一个键：没在放就开始，正在放就暂停 / 继续。
 */
public final class ModKeybinds {
    private ModKeybinds() {
    }

    /** 按键分类：显示在“控制-按键绑定”里的分组名。 */
    public static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(cn.nightmare9948.disccrafting.DiscCrafting.id("main"));

    public static KeyMapping OPEN_MENU;
    public static KeyMapping TOGGLE_PLAY;
    public static KeyMapping VOLUME;

    public static void register() {
        OPEN_MENU = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.disc_crafting.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
        TOGGLE_PLAY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.disc_crafting.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY));
        VOLUME = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.disc_crafting.panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
    }

    /**
     * 这次按键是不是“播放 / 暂停”上绑的键。
     * 界面开着的时候原版不会再把按键交给快捷键，得靠界面自己拿这个判断一下，
     * 玩家在随身听控制界面里按 N 才还能播放 / 暂停。
     */
    public static boolean isTogglePlayKey(KeyEvent event) {
        KeyMapping toggle = TOGGLE_PLAY;
        return toggle != null && toggle.matches(event);
    }
}
