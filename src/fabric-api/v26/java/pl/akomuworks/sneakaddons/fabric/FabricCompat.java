package pl.akomuworks.sneakaddons.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import java.util.function.IntConsumer;

/** Fabric API calls that differ between versions. */
final class FabricCompat {
    private FabricCompat() {
    }

    static KeyMapping register(KeyMapping key) {
        return KeyMappingHelper.registerKeyMapping(key);
    }

    static InputConstants.Key boundKey(KeyMapping key) {
        return KeyMappingHelper.getBoundKeyOf(key);
    }

    static void addWidget(Screen screen, AbstractWidget widget) {
        Screens.getWidgets(screen).add(widget);
    }

    static void onKeyPressed(Screen screen, IntConsumer action) {
        ScreenKeyboardEvents.afterKeyPress(screen).register((s, event) -> action.accept(event.key()));
    }

    static void onMouseClick(Screen screen, Runnable action) {
        ScreenMouseEvents.beforeMouseClick(screen).register((s, event) -> action.run());
    }
}
