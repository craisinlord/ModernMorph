package com.craisinlord.morph.api.mob.trait;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class MobEffectResistanceTrait extends Trait<MobEffectResistanceTrait>
        implements IEventBusRequired
{
    @com.google.gson.annotations.SerializedName("effectId")
    public String MobEffectId;

    public transient MobEffect MobEffectObj;
    public transient float lastStrength = 0F;

    public MobEffectResistanceTrait()
    {
        type = "traitMobEffectResistance";
    }

    @Override
    public void addHooks()
    {
        if(MobEffectId != null)
        {
            if(MobEffectId.equals("*")) //immune to all MobEffects
            {
                super.addHooks();
            }
            else
            {
                ResourceLocation MobEffectRL = new ResourceLocation(MobEffectId);
                MobEffect theMobEffect = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.get(MobEffectRL);
                if(theMobEffect != null)
                {
                    MobEffectObj = theMobEffect;
                    super.addHooks();
                }
            }
        }
    }

    @Override
    public void tick(float strength)
    {
        lastStrength = strength;

        if(MobEffectObj != null && lastStrength == 1F)
        {
            if(MobEffectId.equals("*")) //immune to all MobEffects
            {
                for(MobEffectInstance MobEffect : player.getActiveEffects())
                {
                    player.removeEffect(MobEffect.getEffect());
                }
            }
            else
            {
                MobEffectInstance potion = player.getEffect(MobEffectObj);
                if(potion != null)
                {
                    player.removeEffect(MobEffectObj);
                }
            }
        }
    }

    @Override
    public MobEffectResistanceTrait copy()
    {
        MobEffectResistanceTrait trait = new MobEffectResistanceTrait();
        trait.MobEffectId = this.MobEffectId;
        return trait;
    }

    @Override
    public boolean canTransitionTo(Trait<?> trait)
    {
        if(trait instanceof MobEffectResistanceTrait)
        {
            return MobEffectId != null && MobEffectId.equals(((MobEffectResistanceTrait)trait).MobEffectId);
        }
        return false;
    }

    @SubscribeEvent
    public void onPotionApplicable(MobEffectEvent.Applicable event)
    {
        if(lastStrength == 1F && event.getEntity() == player && (MobEffectId != null && MobEffectId.equals("*") || event.getEffectInstance().getEffect() == MobEffectObj))
        {
            event.setResult(Event.Result.DENY);
        }
    }
}

