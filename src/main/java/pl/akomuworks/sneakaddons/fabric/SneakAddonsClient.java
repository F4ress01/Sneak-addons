package pl.akomuworks.sneakaddons.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

public final class SneakAddonsClient implements ClientModInitializer {
    public static final String MOD_ID = "sneak-addons";

    private static KeyMapping switchModeKey;

    private final GuiSneakController guiSneak = new GuiSneakController();

    @Override
    public void onInitializeClient() {
        switchModeKey = Compat.registerSwitchModeKey();

        ClientTickEvents.START_CLIENT_TICK.register(this::onStartTick);

        // Runs right after vanilla releases all keys for the new screen, so there is no one-tick stand up.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                Compat.onMouseClick(screen, guiSneak::onMouseClick);
                guiSneak.open(client);
            }
        });
    }

    public static KeyMapping switchModeKey() {
        return switchModeKey;
    }

    private void onStartTick(Minecraft client) {
        while (switchModeKey.consumeClick()) {
            switchSneakMode(client);
        }
        guiSneak.tick(client);
    }

    private void switchSneakMode(Minecraft client) {
        if (client.player == null) {
            return;
        }
        boolean toggle = !client.options.toggleCrouch().get();
        client.options.toggleCrouch().set(toggle);
        client.options.save();
        if (!toggle) {
            // Otherwise a latched sneak would stay stuck after switching to hold mode.
            client.options.keyShift.setDown(false);
        }
        Compat.overlay(client.player, Component.translatable(
                toggle ? "message.sneak-addons.toggle_on" : "message.sneak-addons.toggle_off"));
    }
}
