package pl.akomuworks.sneakaddons.neoforge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import pl.akomuworks.sneakaddons.mc.GuiSneakController;
import pl.akomuworks.sneakaddons.mc.SneakModeSwitcher;
import pl.akomuworks.sneakaddons.mc.VersionCompat;

/** Wires the shared sneak logic to NeoForge events. */
final class NeoForgeClientSetup {
    private NeoForgeClientSetup() {
    }

    static void init(IEventBus modBus) {
        KeyMapping switchModeKey = VersionCompat.createSwitchModeKey();
        GuiSneakController guiSneak = new GuiSneakController(KeyMapping::getKey);

        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(switchModeKey));

        Ticks.onStart(() -> {
            Minecraft client = Minecraft.getInstance();
            while (switchModeKey.consumeClick()) {
                SneakModeSwitcher.switchMode(client);
            }
            guiSneak.tick(client);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
            if (event.getScreen() instanceof AbstractContainerScreen<?>) {
                guiSneak.open(Minecraft.getInstance());
            }
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> guiSneak.onMouseClick());
    }
}
