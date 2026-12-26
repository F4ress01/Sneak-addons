package pl.akomuworks.sneakaddons.neoforge;

import net.neoforged.neoforge.client.event.ScreenEvent;

/** Reads the key of a screen key event; the accessor differs between versions. */
final class Keys {
    private Keys() {
    }

    static int of(ScreenEvent.KeyPressed event) {
        return event.getKeyEvent().key();
    }
}
