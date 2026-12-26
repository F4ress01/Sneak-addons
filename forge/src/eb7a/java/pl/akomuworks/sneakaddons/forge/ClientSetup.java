package pl.akomuworks.sneakaddons.forge;

import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

final class ClientSetup {
    private ClientSetup() {
    }

    static void init(FMLJavaModLoadingContext context) {
        SneakLogic logic = new SneakLogic();
        RegisterKeyMappingsEvent.getBus(context.getModBusGroup()).addListener(event -> event.register(logic.switchModeKey));
        TickEvent.ClientTickEvent.Pre.BUS.addListener(event -> logic.startTick());
        ScreenEvent.Init.Post.BUS.addListener(event -> logic.screenInit(event.getScreen()));
        ScreenEvent.MouseButtonPressed.Pre.BUS.addListener(event -> {
            logic.mouseClick();
        });
    }
}
