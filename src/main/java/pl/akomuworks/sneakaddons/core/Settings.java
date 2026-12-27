package pl.akomuworks.sneakaddons.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/** The mod's on/off switches, stored as a small properties file. Everything is on by default. */
public final class Settings {
    public enum Option {
        INVENTORY, STORAGE, FURNACE, OTHER_CONTAINERS, OTHER_SCREENS, INDICATOR, MODE_KEY;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final Path file;
    private final Map<Option, Boolean> values = new EnumMap<>(Option.class);

    private Settings(Path file) {
        this.file = file;
    }

    /** A missing or unreadable file gives the defaults. */
    public static Settings load(Path file) {
        Settings settings = new Settings(file);
        Properties properties = new Properties();
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                properties.clear();
            }
        }
        for (Option option : Option.values()) {
            settings.values.put(option, !"false".equalsIgnoreCase(properties.getProperty(option.id(), "true").trim()));
        }
        return settings;
    }

    public boolean get(Option option) {
        return values.get(option);
    }

    public void toggle(Option option) {
        values.put(option, !get(option));
    }

    public void save() throws IOException {
        Properties properties = new Properties();
        values.forEach((option, value) -> properties.setProperty(option.id(), value.toString()));
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            properties.store(writer, "Sneak addons");
        }
    }
}
