package com.craisinlord.morph.ichunutil.client.core;

import com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs;
import com.craisinlord.morph.ichunutil.client.render.RenderHelper;
import com.craisinlord.morph.ichunutil.common.iChunUtil;
import com.craisinlord.morph.ichunutil.common.util.ObfHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EventHandlerClient
{
    public static Screen getConfigGui(Minecraft mc, Screen parentScreen) { return new WorkspaceConfigs(parentScreen); } //for mod config compat

    public int ticks;

    public float partialTick;

    public int screenWidth;
    public int screenHeight;

    @SubscribeEvent
    public void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event)
    {
        if(event.phase == TickEvent.Phase.START && false)
        {
            ticks++;
        }
    }

    @SubscribeEvent
    public void onRenderTick(net.minecraftforge.event.TickEvent.RenderTickEvent event)
    {
        if(event.phase != TickEvent.Phase.START) return;

        Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        partialTick = event.renderTickTime;

        if(screenWidth != mc.getWindow().getWidth() || screenHeight != mc.getWindow().getHeight())
        {
            screenWidth = mc.getWindow().getWidth();
            screenHeight = mc.getWindow().getHeight();

            for(RenderTarget buffer : RenderHelper.frameBuffers)
            {
                buffer.resize(screenWidth, screenHeight, Minecraft.ON_OSX);
            }
        }
    }

    // disabled event
    public void onGuiInit(ScreenEvent.Init.Post event)
    {
    }
}
