package pl.akomuworks.sneakaddons.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GuiSneakStateTest {
    @Test
    void holdModeFollowsKey() {
        GuiSneakState state = new GuiSneakState(false, false);
        assertTrue(state.update(true, false, false));
        assertFalse(state.update(false, false, false));
    }

    @Test
    void holdModeIgnoresNewPressWhileBlocked() {
        GuiSneakState state = new GuiSneakState(false, false);
        assertFalse(state.update(true, false, true));
    }

    @Test
    void holdModeKeepsSneakWhileKeyStaysHeldAndBlocked() {
        GuiSneakState state = new GuiSneakState(true, true);
        assertTrue(state.update(true, false, true));
    }

    @Test
    void toggleModeFlipsOnTap() {
        GuiSneakState state = new GuiSneakState(true, false);
        assertTrue(state.update(true, true, false));
        assertFalse(state.update(false, true, false));
    }

    @Test
    void toggleModeIgnoresShiftClick() {
        GuiSneakState state = new GuiSneakState(false, false);
        state.update(true, true, false);
        state.onMouseClick();
        assertFalse(state.update(false, true, false));
    }

    @Test
    void toggleModeIgnoresKeyAlreadyHeldWhenOpened() {
        GuiSneakState state = new GuiSneakState(true, true);
        assertTrue(state.update(false, true, false));
    }
}
