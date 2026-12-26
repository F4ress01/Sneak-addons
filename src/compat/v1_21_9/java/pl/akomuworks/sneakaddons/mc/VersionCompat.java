package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** Minecraft calls that differ between versions. This copy is for the "v1_21_9" group. */
public final class VersionCompat {
    private static KeyMapping.Category category;

    private VersionCompat() {
    }

    public static KeyMapping createKey(String name, int code) {
        if (category == null) {
            category = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("sneak-addons", "main"));
        }
        return new KeyMapping(name, InputConstants.Type.KEYSYM, code, category);
    }

    public static long windowHandle(Minecraft client) {
        return client.getWindow().handle();
    }

    public static boolean isKeyDown(Minecraft client, int code) {
        return InputConstants.isKeyDown(client.getWindow(), code);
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
