package pl.akomuworks.sneakaddons.core;

/**
 * Decides whether the player should sneak while a container screen is open.
 * Has no Minecraft or loader imports, so future loader/version ports can reuse it.
 */
public final class GuiSneakState {
    private boolean sneaking;
    private boolean keyWasDown;
    private boolean pendingTap;

    /**
     * @param sneaking whether the player was sneaking when the screen opened
     * @param keyDown  whether the sneak key is physically held at that moment
     */
    public GuiSneakState(boolean sneaking, boolean keyDown) {
        this.sneaking = sneaking;
        this.keyWasDown = keyDown;
    }

    /**
     * Called once per client tick.
     *
     * @param keyDown    whether the sneak key is physically held
     * @param toggleMode whether vanilla "Toggle Sneak" is enabled
     * @param blocked    whether new presses must be ignored (typing, riding, flying)
     * @return whether the player should be sneaking
     */
    public boolean update(boolean keyDown, boolean toggleMode, boolean blocked) {
        boolean pressed = keyDown && !keyWasDown;
        boolean released = !keyDown && keyWasDown;
        keyWasDown = keyDown;

        if (!toggleMode) {
            if (!keyDown) {
                sneaking = false;
            } else if (!blocked) {
                sneaking = true;
            }
            return sneaking;
        }

        if (pressed) {
            pendingTap = !blocked;
        }
        if (released && pendingTap) {
            sneaking = !sneaking;
            pendingTap = false;
        }
        return sneaking;
    }

    /** A mouse click means the sneak key is being used for shift-clicking, not for sneaking. */
    public void onMouseClick() {
        pendingTap = false;
    }

    public boolean isSneaking() {
        return sneaking;
    }
}
