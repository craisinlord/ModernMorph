package com.craisinlord.morph.mixin;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin
{
    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    protected void playStepSound(BlockPos pos, BlockState blockState, CallbackInfo ci)
    {
        if(((Entity)(Object)this) instanceof Player)
        {
            MorphInfo info = MorphHandler.INSTANCE.getMorphInfo((Player)(Object)this);
            if(info != null && info.isMorphed())
            {
                info.playStepSound(pos, blockState);
                ci.cancel();
            }
        }
    }

    @Inject(method = "playSwimSound", at = @At("HEAD"), cancellable = true)
    protected void playSwimSound(float volume, CallbackInfo ci)
    {
        if(((Entity)(Object)this) instanceof Player)
        {
            MorphInfo info = MorphHandler.INSTANCE.getMorphInfo((Player)(Object)this);
            if(info != null && info.isMorphed())
            {
                info.playSwimSound();
                ci.cancel();
            }
        }
    }
}
