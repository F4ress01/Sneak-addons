package pl.akomuworks.sneakaddons.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;
import pl.akomuworks.sneakaddons.core.GuiSneakState;

/** Applies {@link GuiSneakState} to the vanilla sneak key while a container screen is open. */
final class GuiSneakController {
    private GuiSneakState state;

    void open(Minecraft client) {
        if (client.player == null) {
            return;
        }
        if (state == null) {
            // The player's input has not been ticked since the screen opened, so this is the in-world state.
            state = new GuiSneakState(client.player.isShiftKeyDown(), isSneakKeyHeld(client));
        }
        apply(client, state.isSneaking());
    }

    void onMouseClick() {
        if (state != null) {
            state.onMouseClick();
        }
    }

    void tick(Minecraft client) {
        if (state == null) {
            return;
        }
        LocalPlayer player = client.player;
        if (player != null && Compat.screen(client) instanceof AbstractContainerScreen<?>) {
            // Sneaking means "dismount" while riding and "descend" while flying: never start it from a GUI.
            boolean blocked = player.isPassenger() || player.getAbilities().flying || isTyping(Compat.screen(client));
            apply(client, state.update(isSneakKeyHeld(client), client.options.toggleCrouch().get(), blocked));
            return;
        }
        // Vanilla restores the old toggle state on close, which would undo a change made inside the GUI.
        if (player != null && Compat.screen(client) == null && client.options.toggleCrouch().get()) {
            apply(client, state.isSneaking());
        }
        state = null;
    }

    private static void apply(Minecraft client, boolean sneak) {
        KeyMapping key = client.options.keyShift;
        if (key.isDown() == sneak) {
            return;
        }
        // In toggle mode vanilla ignores releases and flips the state on every press.
        key.setDown(client.options.toggleCrouch().get() || sneak);
    }

    private static boolean isSneakKeyHeld(Minecraft client) {
        InputConstants.Key key = Compat.boundKey(client.options.keyShift);
        if (key.getValue() == InputConstants.UNKNOWN.getValue()) {
            return false;
        }
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(Compat.windowHandle(client), key.getValue()) == GLFW.GLFW_PRESS;
        }
        return key.getType() == InputConstants.Type.KEYSYM
                && Compat.isKeyDown(client, key.getValue());
    }

    private static boolean isTyping(Screen screen) {
        return screen.children().stream()
                .anyMatch(child -> child instanceof EditBox box && box.canConsumeInput());
    }
}
