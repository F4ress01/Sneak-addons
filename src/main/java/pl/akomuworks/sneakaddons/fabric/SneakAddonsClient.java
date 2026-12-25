package pl.akomuworks.sneakaddons.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class SneakAddonsClient implements ClientModInitializer {
    public static final String MOD_ID = "sneak-addons";

    private static KeyMapping switchModeKey;

    private final GuiSneakController guiSneak = new GuiSneakController();

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        switchModeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sneak-addons.switch_sneak_mode",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                category));

        ClientTickEvents.START_CLIENT_TICK.register(this::onStartTick);

        // Runs right after vanilla releases all keys for the new screen, so there is no one-tick stand up.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenMouseEvents.beforeMouseClick(screen).register((s, event) -> guiSneak.onMouseClick());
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
        client.player.displayClientMessage(Component.translatable(
                toggle ? "message.sneak-addons.toggle_on" : "message.sneak-addons.toggle_off"), true);
    }
}
