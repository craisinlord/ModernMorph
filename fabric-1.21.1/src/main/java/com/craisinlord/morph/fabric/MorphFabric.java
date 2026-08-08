package com.craisinlord.morph.fabric;

import net.fabricmc.api.ModInitializer;
import com.craisinlord.morph.Morph;

public class MorphFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Morph.init();
    }
}
