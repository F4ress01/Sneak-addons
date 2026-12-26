package pl.akomuworks.sneakaddons.mc;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Flips vanilla "Toggle Sneak" and tells the player which mode is now active. */
public final class SneakModeSwitcher {
    private SneakModeSwitcher() {
    }

    public static void switchMode(Minecraft client) {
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
        VersionCompat.overlay(client.player, Component.translatable(
                toggle ? "message.sneak-addons.toggle_on" : "message.sneak-addons.toggle_off"));
    }
}
