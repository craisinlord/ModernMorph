package com.craisinlord.morph.forge;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.client.ClientEventHandlerImpl;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public class ForgeEventHandlerClient extends ClientEventHandlerImpl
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
    public void onPlayerTick(PlayerTickEvent event)
    {
        if(event.phase == TickEvent.Phase.END && event.player.level().isClientSide())
        {
            onClientPlayerTick(event.player);
        }
    }

    @SubscribeEvent
    public void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event)
    {
        if(event.phase != TickEvent.Phase.START) return;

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
            hudHandler.onHudRender(event.getGuiGraphics(), event.getPartialTick());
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
    public void onRawMouseInput(net.minecraftforge.client.event.InputEvent.MouseButton.Pre event)
    {
        if(hudHandler != null && hudHandler.onRawMouseButton(event.getButton(), event.getAction()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMouseScroll(net.minecraftforge.client.event.InputEvent.MouseScrollingEvent event)
    {
        if(hudHandler != null && hudHandler.onMouseScroll(event.getScrollDelta()))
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

