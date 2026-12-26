package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import pl.akomuworks.sneakaddons.core.GuiSneakState;

/** Applies {@link GuiSneakState} to the vanilla sneak key while a container screen is open. */
public final class GuiSneakController {
    private final Function<KeyMapping, InputConstants.Key> boundKey;
    private GuiSneakState state;

    /** @param boundKey how this loader reads the key a mapping is bound to */
    public GuiSneakController(Function<KeyMapping, InputConstants.Key> boundKey) {
        this.boundKey = boundKey;
    }

    public void open(Minecraft client) {
        if (client.player == null) {
            return;
        }
        if (state == null) {
            // The player's input has not been ticked since the screen opened, so this is the in-world state.
            state = new GuiSneakState(client.player.isShiftKeyDown(), isSneakKeyHeld(client));
        }
        apply(client, state.isSneaking());
    }

    public void onMouseClick() {
        if (state != null) {
            state.onMouseClick();
        }
    }

    public void tick(Minecraft client) {
        if (state == null) {
            return;
        }
        LocalPlayer player = client.player;
        if (player != null && VersionCompat.screen(client) instanceof AbstractContainerScreen<?>) {
            // Sneaking means "dismount" while riding and "descend" while flying: never start it from a GUI.
            boolean blocked = player.isPassenger() || player.getAbilities().flying || isTyping(VersionCompat.screen(client));
            apply(client, state.update(isSneakKeyHeld(client), client.options.toggleCrouch().get(), blocked));
            return;
        }
        // Vanilla restores the old toggle state on close, which would undo a change made inside the GUI.
        if (player != null && VersionCompat.screen(client) == null && client.options.toggleCrouch().get()) {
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

    private boolean isSneakKeyHeld(Minecraft client) {
        InputConstants.Key key = boundKey.apply(client.options.keyShift);
        if (key.getValue() == InputConstants.UNKNOWN.getValue()) {
            return false;
        }
        if (key.getType() == InputConstants.Type.MOUSE) {
            return VersionCompat.isMouseDown(client, key.getValue());
        }
        return VersionCompat.isKeyboard(key) && VersionCompat.isKeyDown(client, key.getValue());
    }

    private static boolean isTyping(Screen screen) {
        return screen.children().stream()
                .anyMatch(child -> child instanceof EditBox box && box.canConsumeInput());
    }
}
