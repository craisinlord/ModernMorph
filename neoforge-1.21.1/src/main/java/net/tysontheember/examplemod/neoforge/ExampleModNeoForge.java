package net.tysontheember.examplemod.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.tysontheember.examplemod.Constants;
import net.tysontheember.examplemod.ExampleMod;

@Mod(Constants.MOD_ID)
public class ExampleModNeoForge {
    public ExampleModNeoForge(IEventBus modEventBus) {
        ExampleMod.init();
    }
}
