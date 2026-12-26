package pl.akomuworks.sneakaddons.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Calls that differ between Minecraft versions. This copy is for the "legacy" group. */
final class Compat {
    private Compat() {
    }

    static KeyMapping registerSwitchModeKey() {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sneak-addons.switch_sneak_mode",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                "key.category.sneak-addons.main"));
    }

    static InputConstants.Key boundKey(KeyMapping key) {
        return KeyBindingHelper.getBoundKeyOf(key);
    }

    static long windowHandle(Minecraft client) {
        return client.getWindow().getWindow();
    }

    static boolean isKeyDown(Minecraft client, int code) {
        return InputConstants.isKeyDown(windowHandle(client), code);
    }

    static void overlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    static void onMouseClick(Screen screen, Runnable action) {
        ScreenMouseEvents.beforeMouseClick(screen).register((s, x, y, button) -> action.run());
    }

    static boolean isKeyboard(InputConstants.Key key) {
        return key.getType() == InputConstants.Type.KEYSYM;
    }

    static boolean isMouseDown(Minecraft client, int button) {
        return GLFW.glfwGetMouseButton(windowHandle(client), button) == GLFW.GLFW_PRESS;
    }

    static Screen screen(Minecraft client) {
        return client.screen;
    }
}
