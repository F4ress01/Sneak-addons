package pl.akomuworks.sneakaddons.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = "sneak_addons", dist = Dist.CLIENT)
public final class SneakAddonsNeoForge {
    public SneakAddonsNeoForge(IEventBus modBus) {
        NeoForgeClientSetup.init(modBus);
    }
}
