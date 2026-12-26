package pl.akomuworks.sneakaddons.neoforge;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TickEvent;

final class Ticks {
    private Ticks() {
    }

    static void onStart(Runnable action) {
        NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.START) {
                action.run();
            }
        });
    }
}
