package com.craisinlord.morph.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;

@Mod(Constants.MOD_ID)
public class MorphNeoForge {
    public MorphNeoForge(IEventBus modEventBus) {
        Morph.init();
    }
}
