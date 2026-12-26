package pl.akomuworks.sneakaddons.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("sneak_addons")
public final class SneakAddonsNeoForge {
    public SneakAddonsNeoForge(IEventBus modBus) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForgeClientSetup.init(modBus);
        }
    }
}
