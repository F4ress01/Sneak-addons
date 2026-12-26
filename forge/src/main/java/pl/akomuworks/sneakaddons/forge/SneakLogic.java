package pl.akomuworks.sneakaddons.forge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import pl.akomuworks.sneakaddons.mc.GuiSneakController;
import pl.akomuworks.sneakaddons.mc.SneakModeSwitcher;
import pl.akomuworks.sneakaddons.mc.VersionCompat;

/** The loader-neutral part of the Forge client; event wiring differs per Forge generation. */
final class SneakLogic {
    final KeyMapping switchModeKey = VersionCompat.createSwitchModeKey();
    private final GuiSneakController guiSneak = new GuiSneakController(KeyMapping::getKey);

    void startTick() {
        Minecraft client = Minecraft.getInstance();
        while (switchModeKey.consumeClick()) {
            SneakModeSwitcher.switchMode(client);
        }
        guiSneak.tick(client);
    }

    void screenInit(Screen screen) {
        if (screen instanceof AbstractContainerScreen<?>) {
            guiSneak.open(Minecraft.getInstance());
        }
    }

    void mouseClick() {
        guiSneak.onMouseClick();
    }
}
