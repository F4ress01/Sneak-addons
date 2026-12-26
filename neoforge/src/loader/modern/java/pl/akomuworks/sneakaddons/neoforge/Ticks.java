package pl.akomuworks.sneakaddons.neoforge;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

final class Ticks {
    private Ticks() {
    }

    static void onStart(Runnable action) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre event) -> action.run());
    }
}
