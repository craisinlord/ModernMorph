package com.craisinlord.morph.fabric;

import com.craisinlord.morph.client.ClientEventHandlerImpl;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;

public class FabricEventHandlerClient extends ClientEventHandlerImpl
{
    public void register()
    {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onDisconnect());
    }

    private void onEndClientTick(Minecraft client)
    {
        onClientTick();
    }

    private void onDisconnect()
    {
        if(hudHandler != null)
        {
            hudHandler.onWorldUnload();
        }
        setPlayerMorphData(null);
    }
}
