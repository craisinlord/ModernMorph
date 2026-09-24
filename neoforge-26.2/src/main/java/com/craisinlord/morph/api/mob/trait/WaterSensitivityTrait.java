package com.craisinlord.morph.api.mob.trait;

import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.IEventBus;

public class WaterSensitivityTrait extends Trait<WaterSensitivityTrait>
{
    public WaterSensitivityTrait()
    {
        type = "traitWaterSensitivity";
    }

    @Override
    public void tick(float strength)
    {
        if(!player.level().isClientSide() && strength == 1F && (player.isInWater() || player.level().isRainingAt(player.blockPosition())))
        {
            player.hurt(player.level().damageSources().drown(), strength);
        }
    }

    @Override
    public WaterSensitivityTrait copy()
    {
        return new WaterSensitivityTrait();
    }
}
