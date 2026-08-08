package net.tysontheember.examplemod.forge;

import net.minecraftforge.fml.common.Mod;
import net.tysontheember.examplemod.Constants;
import net.tysontheember.examplemod.ExampleMod;

@Mod(Constants.MOD_ID)
public class ExampleModForge {
    public ExampleModForge() {
        ExampleMod.init();
    }
}
