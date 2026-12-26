package pl.akomuworks.sneakaddons.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import pl.akomuworks.sneakaddons.mc.SneakClient;

public final class SneakAddonsClient implements ClientModInitializer {
    private static SneakClient sneak;

    @Override
    public void onInitializeClient() {
        sneak = new SneakClient(FabricCompat::boundKey);
        FabricCompat.register(sneak.switchModeKey());
        FabricCompat.register(sneak.settingsKey());

        ClientTickEvents.START_CLIENT_TICK.register(client -> sneak.startTick());

        // Runs right after vanilla releases all keys for the new screen, so there is no one-tick stand up.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                FabricCompat.onMouseClick(screen, sneak::mouseClick);
                sneak.screenInit(screen, button -> FabricCompat.addWidget(screen, button));
            }
        });
    }

    public static SneakClient sneak() {
        return sneak;
    }
}
