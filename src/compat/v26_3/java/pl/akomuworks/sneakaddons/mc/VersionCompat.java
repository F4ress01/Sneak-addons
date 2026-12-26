package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.FloatBuffer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLMouse;

/** Minecraft calls that differ between versions. This copy is for the "v26_3" group. */
public final class VersionCompat {
    private static KeyMapping.Category category;

    private VersionCompat() {
    }

    public static KeyMapping createKey(String name, int code) {
        if (category == null) {
            category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sneak-addons", "main"));
        }
        return new KeyMapping(name, InputConstants.Type.KEYBOARD, code, category);
    }

    public static boolean isKeyDown(Minecraft client, int code) {
        return InputConstants.isKeyDown(code);
    }

    public static boolean isKeyboard(InputConstants.Key key) {
        return key.getType() == InputConstants.Type.KEYBOARD;
    }

    public static boolean isMouseDown(Minecraft client, int button) {
        int held = SDLMouse.SDL_GetMouseState((FloatBuffer) null, (FloatBuffer) null);
        return (held & (1 << (button - 1))) != 0;
    }

    public static void overlay(LocalPlayer player, Component message) {
        player.sendOverlayMessage(message);
    }

    public static Screen screen(Minecraft client) {
        return client.gui.screen();
    }

    public static void setScreen(Minecraft client, Screen screen) {
        client.gui.setScreen(screen);
    }

    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }
}
