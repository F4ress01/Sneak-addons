package pl.akomuworks.sneakaddons.forge;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import pl.akomuworks.sneakaddons.mc.SneakClient;

final class ClientSetup {
    private ClientSetup() {
    }

    static void init(IEventBus modBus) {
        SneakClient sneak = new SneakClient(KeyMapping::getKey);
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(sneak.switchModeKey());
            event.register(sneak.settingsKey());
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.START) {
                sneak.startTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> 
                sneak.screenInit(event.getScreen(), event::addListener));
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) ->
                sneak.keyPressed(event.getScreen(), event.getKeyCode()));
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> sneak.mouseClick());
    }
}
