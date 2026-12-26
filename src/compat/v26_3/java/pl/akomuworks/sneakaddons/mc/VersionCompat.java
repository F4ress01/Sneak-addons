package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.FloatBuffer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLMouse;

/** Minecraft calls that differ between versions. This copy is for the "v26_3" group. */
public final class VersionCompat {
    private VersionCompat() {
    }

    public static KeyMapping createSwitchModeKey() {
        return new KeyMapping(
                "key.sneak-addons.switch_sneak_mode",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sneak-addons", "main")));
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
}
