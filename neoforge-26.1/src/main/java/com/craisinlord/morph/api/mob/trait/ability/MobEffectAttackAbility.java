package com.craisinlord.morph.api.mob.trait.ability;

import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.trait.IEventBusRequired;
import com.craisinlord.morph.api.mob.trait.Trait;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class MobEffectAttackAbility extends Ability<MobEffectAttackAbility>
        implements IEventBusRequired
{
    @com.google.gson.annotations.SerializedName("effectId")
    public String MobEffectId;
    public Integer duration;
    public Integer amplifier;

    public transient MobEffect MobEffectObj;
    public transient float lastStrength = 0F;

    public MobEffectAttackAbility()
    {
        type = "abilityMobEffectAttack";
    }

    @Override
    public void addHooks()
    {
        if(MobEffectId != null)
        {
            Identifier MobEffectRL = Identifier.parse(MobEffectId);
            MobEffect theMobEffect = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.get(MobEffectRL).map(net.minecraft.core.Holder.Reference::value).orElse(null);
            if(theMobEffect != null)
            {
                MobEffectObj = theMobEffect;
                super.addHooks();
            }
        }
    }

    @Override
    public void tick(float strength)
    {
        lastStrength = strength;
    }

    @Override
    public MobEffectAttackAbility copy()
    {
        MobEffectAttackAbility trait = new MobEffectAttackAbility();
        trait.MobEffectId = this.MobEffectId;
        trait.slot = this.slot;
        return trait;
    }

    @Override
    public boolean canTransitionTo(Trait<?> trait)
    {
        if(trait instanceof MobEffectAttackAbility)
        {
            return MobEffectId != null && MobEffectId.equals(((MobEffectAttackAbility)trait).MobEffectId);
        }
        return false;
    }

    @SubscribeEvent
    public void onLivingAttack(LivingIncomingDamageEvent event)
    {
        if(lastStrength == 1F && event.getSource().getDirectEntity() == player && MorphApi.getApiImpl().canUseAbility(player, this))
        {
            event.getEntity().addEffect(new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(MobEffectObj), duration != null ? duration : 200, amplifier != null ? amplifier: 0));
        }
    }
}
