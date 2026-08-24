package com.craisinlord.morph.mixin;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.client.hud.HudHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class FabricMouseInputMixin
{
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void morph$onPress(long window, int button, int action, int mods, CallbackInfo ci)
    {
        HudHandler hudHandler = Morph.clientEventHandler == null ? null : Morph.clientEventHandler.getHudHandler();
        if (hudHandler != null && hudHandler.onRawMouseButton(button, action))
        {
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void morph$onScroll(long window, double scrollDeltaX, double scrollDeltaY, CallbackInfo ci)
    {
        HudHandler hudHandler = Morph.clientEventHandler == null ? null : Morph.clientEventHandler.getHudHandler();
        if (hudHandler != null && hudHandler.onMouseScroll(scrollDeltaY))
        {
            ci.cancel();
        }
    }
}
