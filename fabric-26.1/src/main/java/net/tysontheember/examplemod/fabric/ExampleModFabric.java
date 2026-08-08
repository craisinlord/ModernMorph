package net.tysontheember.examplemod.fabric;

import net.fabricmc.api.ModInitializer;
import net.tysontheember.examplemod.ExampleMod;

public class ExampleModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ExampleMod.init();
    }
}
