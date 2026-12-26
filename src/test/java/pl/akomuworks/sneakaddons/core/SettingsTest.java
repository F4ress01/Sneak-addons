package pl.akomuworks.sneakaddons.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {
    @TempDir
    Path dir;

    @Test
    void everythingIsOnByDefault() {
        Settings settings = Settings.load(dir.resolve("missing.properties"));
        for (Settings.Option option : Settings.Option.values()) {
            assertTrue(settings.get(option));
        }
    }

    @Test
    void changesSurviveSaving() throws IOException {
        Path file = dir.resolve("config/sneak-addons.properties");
        Settings settings = Settings.load(file);
        settings.toggle(Settings.Option.FURNACE);
        settings.save();
        assertFalse(Settings.load(file).get(Settings.Option.FURNACE));
        assertTrue(Settings.load(file).get(Settings.Option.STORAGE));
    }
}
