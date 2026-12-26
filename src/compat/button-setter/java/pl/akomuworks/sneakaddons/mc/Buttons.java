package pl.akomuworks.sneakaddons.mc;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Button calls that changed between versions (1.19.3 and 26.4). */
final class Buttons {
    private Buttons() {
    }

    static Button create(int x, int y, int width, Component label, Runnable action) {
        return Button.builder(label, button -> action.run()).bounds(x, y, width, 20).build();
    }

    static void setVisible(Button button, boolean visible) {
        button.setVisible(visible);
    }
}
