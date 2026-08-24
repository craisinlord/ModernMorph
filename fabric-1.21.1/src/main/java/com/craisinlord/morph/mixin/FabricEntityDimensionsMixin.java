package com.craisinlord.morph.mixin;

import com.craisinlord.morph.common.core.ServerEventHandlerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class FabricEntityDimensionsMixin
{
    @Unique
    private static final ServerEventHandlerImpl morph$serverEventHandler = new ServerEventHandlerImpl();

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void morph$overrideMorphedDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir)
    {
        EntityDimensions morphed = morph$serverEventHandler.getMorphedDimensions((Entity)(Object)this);
        if (morphed != null)
        {
            cir.setReturnValue(morphed);
        }
    }
}
