package pl.akomuworks.sneakaddons.mc;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;
import pl.akomuworks.sneakaddons.core.Settings;

/** A list of on/off buttons. It uses only vanilla widgets, so it needs no drawing code. */
public final class SettingsScreen extends Screen {
    private static final int WIDTH = 220;
    private final Settings settings;

    public SettingsScreen(Settings settings) {
        super(Component.translatable("screen.sneak-addons.settings"));
        this.settings = settings;
    }

    @Override
    protected void init() {
        Settings.Option[] options = Settings.Option.values();
        int x = (width - WIDTH) / 2;
        int y = Math.max(4, (height - (options.length + 2) * 22) / 2);

        Button heading = Buttons.create(x, y, WIDTH, title, () -> { });
        heading.active = false;
        addRenderableWidget(heading);

        for (Settings.Option option : options) {
            y += 22;
            Button[] button = new Button[1];
            button[0] = Buttons.create(x, y, WIDTH, label(option), () -> {
                settings.toggle(option);
                button[0].setMessage(label(option));
            });
            addRenderableWidget(button[0]);
        }
        addRenderableWidget(Buttons.create(x, y + 26, WIDTH, Component.translatable("gui.done"), this::onClose));
    }

    private Component label(Settings.Option option) {
        return Component.translatable("option.sneak-addons." + option.id())
                .append(": ")
                .append(Component.translatable(settings.get(option) ? "options.on" : "options.off"));
    }

    @Override
    public void onClose() {
        try {
            settings.save();
        } catch (IOException e) {
            LoggerFactory.getLogger("sneak-addons").warn("Could not save settings", e);
        }
        VersionCompat.setScreen(Minecraft.getInstance(), null);
    }
}
