package com.craisinlord.morph.mixin;

import com.craisinlord.morph.client.render.hand.HandHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 26.1 moved hands to AvatarRenderer, everything goes thru submit now
@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin
{
    @Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
    private void morph$renderRightHand(PoseStack stack, SubmitNodeCollector collector, int light, Identifier texture, boolean slimModel, CallbackInfo ci)
    {
        if(Minecraft.getInstance().player instanceof LocalPlayer localPlayer)
        {
            AvatarRenderer<?> renderer = (AvatarRenderer<?>)(Object)this;
            HandHandler.instance.updateLastMorphInfo();
            if(HandHandler.instance.renderInteractionHand(renderer, stack, collector, light, localPlayer, texture, slimModel))
            {
                ci.cancel();
            }
        }
    }

    @Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
    private void morph$renderLeftHand(PoseStack stack, SubmitNodeCollector collector, int light, Identifier texture, boolean slimModel, CallbackInfo ci)
    {
        if(Minecraft.getInstance().player instanceof LocalPlayer localPlayer)
        {
            AvatarRenderer<?> renderer = (AvatarRenderer<?>)(Object)this;
            HandHandler.instance.updateLastMorphInfo();
            if(HandHandler.instance.renderInteractionHand(renderer, stack, collector, light, localPlayer, texture, slimModel))
            {
                ci.cancel();
            }
        }
    }
}
