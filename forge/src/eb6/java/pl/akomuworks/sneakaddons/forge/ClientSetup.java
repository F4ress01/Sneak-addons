package pl.akomuworks.sneakaddons.forge;

import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class ClientSetup {
    private ClientSetup() {
    }

    static void init(IEventBus modBus) {
        SneakLogic logic = new SneakLogic();
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(logic.switchModeKey));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.START) {
                logic.startTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> logic.screenInit(event.getScreen()));
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> logic.mouseClick());
    }
}
