package com.craisinlord.morph.forge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class AlexsMobsBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAlexsMobsProjectile", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsSkunkSpray", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsFarseerBeam", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsBunfungusSlam", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsMurmurHeadLunge", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsSkreecherClap", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsRockyRollerRoll", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsBaldEagleTackle", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsGiantSquidGrab", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsMimicOctopusMimic", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsMobsStraddlerLaunch", ConfigurableBridgeActionAbility.class);
    }

    private AlexsMobsBridgeTraits()
    {
    }
}

