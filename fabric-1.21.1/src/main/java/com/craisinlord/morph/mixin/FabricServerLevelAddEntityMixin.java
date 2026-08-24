package com.craisinlord.morph.mixin;

import com.craisinlord.morph.common.core.ServerEventHandlerImpl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class FabricServerLevelAddEntityMixin
{
    @Unique
    private static final ServerEventHandlerImpl morph$serverEventHandler = new ServerEventHandlerImpl();

    // fabric's ENTITY_LOAD cant be cancelled so mixin it is
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void morph$cancelGhostEntityJoin(Entity entity, CallbackInfoReturnable<Boolean> cir)
    {
        if (morph$serverEventHandler.shouldCancelEntityJoin(entity))
        {
            cir.setReturnValue(false);
        }
    }
}
