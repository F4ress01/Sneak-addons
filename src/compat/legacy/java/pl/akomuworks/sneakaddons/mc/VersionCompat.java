package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Minecraft calls that differ between versions. This copy is for the "legacy" group. */
public final class VersionCompat {
    private static String category;

    private VersionCompat() {
    }

    public static KeyMapping createKey(String name, int code) {
        if (category == null) {
            category = "key.category.sneak-addons.main";
        }
        return new KeyMapping(name, InputConstants.Type.KEYSYM, code, category);
    }

    public static long windowHandle(Minecraft client) {
        return client.getWindow().getWindow();
    }

    public static boolean isKeyDown(Minecraft client, int code) {
        return InputConstants.isKeyDown(windowHandle(client), code);
    }

    public static boolean isKeyboard(InputConstants.Key key) {
        return key.getType() == InputConstants.Type.KEYSYM;
    }

    public static boolean isMouseDown(Minecraft client, int button) {
        return GLFW.glfwGetMouseButton(windowHandle(client), button) == GLFW.GLFW_PRESS;
    }

    public static void overlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    public static Screen screen(Minecraft client) {
        return client.screen;
    }

    public static void setScreen(Minecraft client, Screen screen) {
        client.setScreen(screen);
    }

    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.visible = visible;
    }
}
