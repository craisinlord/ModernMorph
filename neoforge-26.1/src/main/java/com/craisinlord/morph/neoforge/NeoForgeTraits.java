package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.api.mob.trait.*;
import com.craisinlord.morph.api.mob.trait.ability.*;
import com.craisinlord.morph.common.mob.TraitHandler;

public class NeoForgeTraits
{
    public static void register()
    {
        TraitHandler.registerTrait("traitHostile", HostileTrait.class);
        TraitHandler.registerTrait("traitImmunityExplosive", ExplosiveImmunityTrait.class);
        TraitHandler.registerTrait("traitImmunityFire", FireImmunityTrait.class);
        TraitHandler.registerTrait("traitImmunityMagic", MagicImmunityTrait.class);
        TraitHandler.registerTrait("traitWaterSensitivity", WaterSensitivityTrait.class);
        TraitHandler.registerTrait("traitUndead", UndeadTrait.class);
        TraitHandler.registerTrait("traitMobEffectResistance", MobEffectResistanceTrait.class);
        TraitHandler.registerTrait("traitEffectResistance", MobEffectResistanceTrait.class); //Alias
        TraitHandler.registerTrait("traitImmunityDamageSource", DamageSourceImmunityTrait.class);
        TraitHandler.registerTrait("traitIntimidate", IntimidateTrait.class);
        TraitHandler.registerTrait("traitMoistSkin", MoistSkinTrait.class);
        TraitHandler.registerTrait("traitSwimmer", SwimmerTrait.class);
        TraitHandler.registerTrait("traitWaterBreather", WaterBreatherTrait.class);
        TraitHandler.registerTrait("abilityMobEffectAttack", MobEffectAttackAbility.class);
        TraitHandler.registerTrait("abilityEffectAttack", MobEffectAttackAbility.class); //Alias
        TraitHandler.registerTrait("abilityFlightFlap", FlightFlapAbility.class);
        TraitHandler.registerTrait("abilityRideable", RideableAbility.class);
    }

    private NeoForgeTraits()
    {
    }
}
