package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class AlexsCavesBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAlexsCavesProjectile", AlexsCavesProjectileAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesTremorzillaBeam", AlexsCavesTremorzillaBeamAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesForsakenSonic", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesGumWormLeapBite", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesTremorsaurusRoar", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesMagnetronPull", AlexsCavesMagnetronPullAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesLicowitchSpell", AlexsCavesLicowitchSpellAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesNucleeperExplosion", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesMineGuardianScan", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesVallumraptorPounce", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAlexsCavesSubterranodonDive", ConfigurableBridgeActionAbility.class);
    }

    private AlexsCavesBridgeTraits()
    {
    }
}
