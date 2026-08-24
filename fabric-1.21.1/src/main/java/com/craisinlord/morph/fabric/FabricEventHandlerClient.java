package com.craisinlord.morph.fabric;

import com.craisinlord.morph.client.ClientEventHandlerImpl;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class FabricEventHandlerClient extends ClientEventHandlerImpl
{
    public void register()
    {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        HudRenderCallback.EVENT.register(this::onHudRender);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onDisconnect());
    }

    private void onEndClientTick(Minecraft client)
    {
        com.craisinlord.morph.ichunutil.client.key.KeyBind.ALL.forEach(com.craisinlord.morph.ichunutil.client.key.KeyBind::tick);

        if(hudHandler != null)
        {
            hudHandler.onClientTick();
        }

        if(client.level != null)
        {
            for(Player player : client.level.players())
            {
                onClientPlayerTick(player);
            }
        }
    }

    private void onHudRender(net.minecraft.client.gui.GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker)
    {
        if(hudHandler != null)
        {
            hudHandler.onHudRender(guiGraphics, deltaTracker.getGameTimeDeltaTicks());
        }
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
