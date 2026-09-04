package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class AlexsMobsBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAlexsMobsProjectile", AlexsMobsProjectileAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsSkunkSpray", AlexsMobsSkunkSprayAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsFarseerBeam", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsBunfungusSlam", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsMurmurHeadLunge", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsSkreecherClap", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsRockyRollerRoll", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsBaldEagleTackle", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsGiantSquidGrab", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsMimicOctopusMimic", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsStraddlerLaunch", AlexsMobsStraddlerLaunchAbility.class);
    }

    private AlexsMobsBridgeTraits()
    {
    }
}
