package pl.akomuworks.sneakaddons.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import pl.akomuworks.sneakaddons.mc.GuiSneakController;
import pl.akomuworks.sneakaddons.mc.SneakModeSwitcher;
import pl.akomuworks.sneakaddons.mc.VersionCompat;

public final class SneakAddonsClient implements ClientModInitializer {
    public static final String MOD_ID = "sneak-addons";

    private static KeyMapping switchModeKey;

    private final GuiSneakController guiSneak = new GuiSneakController(FabricCompat::boundKey);

    @Override
    public void onInitializeClient() {
        switchModeKey = FabricCompat.register(VersionCompat.createSwitchModeKey());

        ClientTickEvents.START_CLIENT_TICK.register(this::onStartTick);

        // Runs right after vanilla releases all keys for the new screen, so there is no one-tick stand up.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                FabricCompat.onMouseClick(screen, guiSneak::onMouseClick);
                guiSneak.open(client);
            }
        });
    }

    public static KeyMapping switchModeKey() {
        return switchModeKey;
    }

    private void onStartTick(Minecraft client) {
        while (switchModeKey.consumeClick()) {
            SneakModeSwitcher.switchMode(client);
        }
        guiSneak.tick(client);
    }
}
