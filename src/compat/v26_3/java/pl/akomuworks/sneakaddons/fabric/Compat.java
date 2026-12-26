package pl.akomuworks.sneakaddons.fabric;

import java.nio.FloatBuffer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLMouse;
import net.minecraft.resources.Identifier;

/** Calls that differ between Minecraft versions. This copy is for the "v26_3" group. */
final class Compat {
    private Compat() {
    }

    static KeyMapping registerSwitchModeKey() {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sneak-addons.switch_sneak_mode",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sneak-addons", "main"))));
    }

    static InputConstants.Key boundKey(KeyMapping key) {
        return KeyMappingHelper.getBoundKeyOf(key);
    }

    static boolean isKeyDown(Minecraft client, int code) {
        return InputConstants.isKeyDown(code);
    }

    static void overlay(LocalPlayer player, Component message) {
        player.sendOverlayMessage(message);
    }

    static void onMouseClick(Screen screen, Runnable action) {
        ScreenMouseEvents.beforeMouseClick(screen).register((s, event) -> action.run());
    }

    static boolean isKeyboard(InputConstants.Key key) {
        return key.getType() == InputConstants.Type.KEYBOARD;
    }

    static boolean isMouseDown(Minecraft client, int button) {
        int held = SDLMouse.SDL_GetMouseState((FloatBuffer) null, (FloatBuffer) null);
        return (held & (1 << (button - 1))) != 0;
    }

    static Screen screen(Minecraft client) {
        return client.gui.screen();
    }
}
