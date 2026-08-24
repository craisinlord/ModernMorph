package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.client.ClientEventHandlerImpl;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class NeoForgeEventHandlerClient extends ClientEventHandlerImpl
{
    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event)
    {
        if(onRenderPlayerPre(event.getEntity(), event.getRenderer(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderNameplate(RenderNameTagEvent event)
    {
        onRenderNameTag(event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event)
    {
        if(event.getEntity().level().isClientSide())
        {
            onClientPlayerTick(event.getEntity());
        }
    }

    @SubscribeEvent
    public void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event)
    {
        com.craisinlord.morph.ichunutil.client.key.KeyBind.ALL.forEach(com.craisinlord.morph.ichunutil.client.key.KeyBind::tick);

        if(hudHandler != null)
        {
            hudHandler.onClientTick();
        }
    }

    @SubscribeEvent
    public void onIngameGuiPost(RenderGuiEvent.Post event)
    {
        if(hudHandler != null)
        {
            hudHandler.onHudRender(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaTicks());
        }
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
    public void onRawMouseInput(net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre event)
    {
        if(hudHandler != null && hudHandler.onRawMouseButton(event.getButton(), event.getAction()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMouseScroll(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event)
    {
        if(hudHandler != null && hudHandler.onMouseScroll(event.getScrollDeltaY()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event)
    {
        setPlayerMorphData(null);
    }
}
