package com.craisinlord.morph.forge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class AlexsCavesBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAlexsCavesProjectile", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesTremorzillaBeam", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesForsakenSonic", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesGumWormLeapBite", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesTremorsaurusRoar", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesMagnetronPull", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesLicowitchSpell", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesNucleeperExplosion", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesMineGuardianScan", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesVallumraptorPounce", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesSubterranodonDive", ConfigurableBridgeActionAbility.class);
    }

    private AlexsCavesBridgeTraits()
    {
    }
}

