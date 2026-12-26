package pl.akomuworks.sneakaddons.mc;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Button creation changed in Minecraft 1.19.3. */
final class Buttons {
    private Buttons() {
    }

    static Button create(int x, int y, int width, Component label, Runnable action) {
        return Button.builder(label, button -> action.run()).bounds(x, y, width, 20).build();
    }
}
