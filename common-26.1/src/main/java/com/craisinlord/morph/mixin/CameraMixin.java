package com.craisinlord.morph.mixin;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin
{
    @Shadow
    protected abstract void move(float x, float y, float z);

    @ModifyConstant(method = "setup", constant = @Constant(floatValue = 4.0F))
    private float morph$modifyDetachedCameraDistance(float original, BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTicks)
    {
        double multiplier = morph$getMultiplier(entity);
        if(multiplier > 0.0D)
        {
            return (float)(original * multiplier);
        }
        return original;
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void morph$pushFirstPersonEyeBack(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTicks, CallbackInfo ci)
    {
        if(detached)
        {
            return;
        }

        double multiplier = morph$getMultiplier(entity);
        if(multiplier <= 1.0D)
        {
            return;
        }

        float offset = (float)Math.min((multiplier - 1.0D) * 0.75D, 6.0D);
        this.move(-offset, 0.0F, 0.0F);
    }

    private static double morph$getMultiplier(Entity entity)
    {
        if(!(entity instanceof Player player))
        {
            return 0.0D;
        }

        MorphInfo info = MorphHandler.INSTANCE.getMorphInfo(player);
        if(info == null || !info.isMorphed())
        {
            return 0.0D;
        }

        return info.getCameraDistanceMultiplier();
    }
}
