package com.craisinlord.morph.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.craisinlord.morph.neoforge.MorphNeoForge;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.Gui.class)
public abstract class ForgeIngameGuiMixin
{
    @Inject(method = "render", at = @At("HEAD"))
    public void renderPre(net.minecraft.client.gui.GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci)
    {
        if(MorphNeoForge.eventHandlerClient != null && MorphNeoForge.eventHandlerClient.hudHandler != null)
        {
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    public void renderPost(net.minecraft.client.gui.GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci)
    {
        if(MorphNeoForge.eventHandlerClient != null && MorphNeoForge.eventHandlerClient.hudHandler != null)
        {
        }
    }
}
