package com.craisinlord.morph.mixin;

import com.craisinlord.morph.api.morph.MorphState;
import com.craisinlord.morph.client.render.MorphRenderHandler;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin
{
    @Shadow
    public abstract <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T entity);

    @Inject(method = "extractEntity", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void morph$extractMorphRenderState(E entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir)
    {
        if(MorphRenderHandler.isRenderingMorph || !(entity instanceof Player player) || player.isRemoved())
        {
            return;
        }

        if(!(MorphHandler.INSTANCE.getMorphInfo(player) instanceof MorphInfoImpl info) || !info.isMorphed())
        {
            return;
        }

        LivingEntity living = resolveRenderedMorphEntity(info, player);
        if(living == null)
        {
            return;
        }

        UUID originalUuid = living.getUUID();
        try
        {
            living.setUUID(player.getUUID());
            MorphState.syncEntityWithPlayer(living, player);

            @SuppressWarnings("unchecked")
            EntityRenderer<LivingEntity, EntityRenderState> renderer = (EntityRenderer<LivingEntity, EntityRenderState>)getRenderer(living);
            EntityRenderState renderState = renderer.createRenderState();
            renderer.extractRenderState(living, renderState, partialTick);
            cir.setReturnValue(renderState);
        }
        finally
        {
            living.setUUID(originalUuid);
        }
    }

    private LivingEntity resolveRenderedMorphEntity(MorphInfoImpl info, Player player)
    {
        if(info.getMorphProgress(1.0F) < 1.0F && info.prevState != null)
        {
            float transition = info.getTransitionProgressLinear(1.0F);
            if(transition < 0.5F)
            {
                return info.prevState.getEntityInstance(player.level(), player);
            }
        }
        return info.nextState == null ? null : info.nextState.getEntityInstance(player.level(), player);
    }
}
