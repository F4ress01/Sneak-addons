package pl.akomuworks.sneakaddons.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;
import pl.akomuworks.sneakaddons.core.Settings;

/** Everything the client does, independent of the mod loader. Loaders only forward events to it. */
public final class SneakClient {
    private final KeyMapping switchModeKey;
    private final KeyMapping settingsKey;
    private final GuiSneakController guiSneak;
    private Settings settings;
    private Button indicator;
    private Screen indicatorScreen;
    private Consumer<Button> indicatorAdder;

    public SneakClient(Function<KeyMapping, InputConstants.Key> boundKey) {
        switchModeKey = VersionCompat.createKey("key.sneak-addons.switch_sneak_mode", InputConstants.KEY_K);
        settingsKey = VersionCompat.createKey("key.sneak-addons.open_settings", InputConstants.KEY_J);
        guiSneak = new GuiSneakController(boundKey, this::handles);
        // CI looks for this line to confirm the mod really loaded.
        LoggerFactory.getLogger("sneak-addons").info("Sneak addons loaded");
    }

    public KeyMapping switchModeKey() {
        return switchModeKey;
    }

    public KeyMapping settingsKey() {
        return settingsKey;
    }

    public Settings settings() {
        if (settings == null) {
            settings = Settings.load(Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("config").resolve("sneak-addons.properties"));
        }
        return settings;
    }

    public void startTick() {
        Minecraft client = Minecraft.getInstance();
        while (switchModeKey.consumeClick()) {
            if (settings().get(Settings.Option.MODE_KEY)) {
                SneakModeSwitcher.switchMode(client);
            }
        }
        while (settingsKey.consumeClick()) {
            if (VersionCompat.screen(client) == null) {
                VersionCompat.setScreen(client, new SettingsScreen(settings()));
            }
        }
        guiSneak.tick(client);
        updateIndicator(client);
    }

    /** @param addWidget adds a widget to the screen in the loader's way */
    public void screenInit(Screen screen, Consumer<Button> addWidget) {
        Minecraft client = Minecraft.getInstance();
        // Some screens replace themselves while initialising (inventory to creative inventory).
        if (VersionCompat.screen(client) != screen || !handles(screen)) {
            return;
        }
        guiSneak.open(client);
        indicatorScreen = screen;
        indicatorAdder = addWidget;
        indicator = null;
        updateIndicator(client);
    }

    public void mouseClick() {
        guiSneak.onMouseClick();
    }

    /** Called after a screen has had its chance to react to a key press. */
    public void keyPressed(Screen screen, int key) {
        Minecraft client = Minecraft.getInstance();
        // Guarantees that Escape leaves the screen while the sneak key is held.
        if (key == InputConstants.KEY_ESCAPE && VersionCompat.screen(client) == screen && handles(screen)
                && screen.shouldCloseOnEsc() && guiSneak.isSneakKeyHeld(client)) {
            screen.onClose();
        }
    }

    // Screens may rebuild their widgets at any time, so the indicator is checked every tick.
    private void updateIndicator(Minecraft client) {
        Screen screen = VersionCompat.screen(client);
        if (screen == null || screen != indicatorScreen || !handles(screen)
                || !settings().get(Settings.Option.INDICATOR)) {
            return;
        }
        if (indicator == null || !screen.children().contains(indicator)) {
            indicator = Buttons.create(4, 4, 70, Component.translatable("indicator.sneak-addons.sneaking"), () -> { });
            indicator.active = false;
            indicatorAdder.accept(indicator);
        }
        // The key state changes immediately; the player's input only follows on its next tick.
        Buttons.setVisible(indicator, client.options.keyShift.isDown());
    }

    /** Whether sneaking in this screen is switched on. */
    private boolean handles(Screen screen) {
        if (screen == null || Minecraft.getInstance().player == null) {
            return false;
        }
        Settings.Option option;
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            option = Settings.Option.INVENTORY;
        } else if (screen instanceof ContainerScreen || screen instanceof ShulkerBoxScreen) {
            option = Settings.Option.STORAGE;
        } else if (screen instanceof AbstractFurnaceScreen<?>) {
            option = Settings.Option.FURNACE;
        } else if (screen instanceof AbstractContainerScreen<?>) {
            option = Settings.Option.OTHER_CONTAINERS;
        } else {
            option = Settings.Option.OTHER_SCREENS;
        }
        return settings().get(option);
    }
}
