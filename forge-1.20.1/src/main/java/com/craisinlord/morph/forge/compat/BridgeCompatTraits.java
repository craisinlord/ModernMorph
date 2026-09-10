package com.craisinlord.morph.forge.compat;

import com.craisinlord.morph.Constants;
import net.minecraftforge.fml.ModList;

public final class BridgeCompatTraits
{
    public static void register()
    {
        registerIfLoaded("antarchy", AntarchyBridgeTraits::register);
        registerIfLoaded("iceandfire", IceAndFireBridgeTraits::register);
        registerIfLoaded("alexsmobs", AlexsMobsBridgeTraits::register);
        registerIfLoaded("alexscaves", AlexsCavesBridgeTraits::register);
        registerIfLoaded("cataclysm", CataclysmBridgeTraits::register);
    }

    private static void registerIfLoaded(String modId, Runnable registrar)
    {
        if(!ModList.get().isLoaded(modId))
        {
            return;
        }

        try
        {
            registrar.run();
            Constants.LOGGER.info("Registered Morph bridge traits for {}", modId);
        }
        catch(LinkageError | RuntimeException e)
        {
            Constants.LOGGER.error("Failed to register Morph bridge traits for {}", modId, e);
        }
    }

    private BridgeCompatTraits()
    {
    }
}

