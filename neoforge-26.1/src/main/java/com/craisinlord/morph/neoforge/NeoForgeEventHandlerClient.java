package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.client.ClientEventHandlerImpl;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

public class NeoForgeEventHandlerClient extends ClientEventHandlerImpl
{
    @SubscribeEvent
    public void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event)
    {
        onClientTick();
    }

    @SubscribeEvent
    public void onWorldUnload(LevelEvent.Unload event)
    {
        if(hudHandler != null && event.getLevel() instanceof net.minecraft.world.level.Level level && level.isClientSide())
        {
            hudHandler.onWorldUnload();
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event)
    {
        setPlayerMorphData(null);
    }
}
