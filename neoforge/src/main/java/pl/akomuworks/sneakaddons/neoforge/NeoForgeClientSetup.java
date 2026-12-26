package pl.akomuworks.sneakaddons.neoforge;

import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import pl.akomuworks.sneakaddons.mc.SneakClient;

/** Wires the shared sneak logic to NeoForge events. */
final class NeoForgeClientSetup {
    private NeoForgeClientSetup() {
    }

    static void init(IEventBus modBus) {
        SneakClient sneak = new SneakClient(KeyMapping::getKey);
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(sneak.switchModeKey());
            event.register(sneak.settingsKey());
        });
        Ticks.onStart(sneak::startTick);
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) ->
                sneak.screenInit(event.getScreen(), event::addListener));
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) ->
                sneak.keyPressed(event.getScreen(), event.getKeyCode()));
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> sneak.mouseClick());
    }
}
