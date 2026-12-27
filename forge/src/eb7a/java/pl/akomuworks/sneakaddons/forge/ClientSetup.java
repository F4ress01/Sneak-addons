package pl.akomuworks.sneakaddons.forge;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import pl.akomuworks.sneakaddons.mc.SneakClient;

final class ClientSetup {
    private ClientSetup() {
    }

    static void init(FMLJavaModLoadingContext context) {
        SneakClient sneak = new SneakClient(KeyMapping::getKey);
        RegisterKeyMappingsEvent.getBus(context.getModBusGroup()).addListener(event -> {
            event.register(sneak.switchModeKey());
            event.register(sneak.settingsKey());
        });
        TickEvent.ClientTickEvent.Pre.BUS.addListener(event -> sneak.startTick());
        ScreenEvent.Init.Post.BUS.addListener(event -> sneak.screenInit(event.getScreen(), event::addListener));
        ScreenEvent.KeyPressed.Post.BUS.addListener(event -> {
            sneak.keyPressed(event.getScreen(), event.getKeyCode());
        });
        ScreenEvent.MouseButtonPressed.Pre.BUS.addListener(event -> {
            sneak.mouseClick();
        });
    }
}
