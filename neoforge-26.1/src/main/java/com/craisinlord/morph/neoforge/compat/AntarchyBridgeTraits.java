package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class AntarchyBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAntarchySpitBugSpit", AntarchySpitBugSpitAbility.class);
        TraitHandler.registerTrait("abilityAntarchyLucidBoltBurst", AntarchyLucidBoltBurstAbility.class);
        TraitHandler.registerTrait("abilityAntarchyBrutalflySpit", AntarchyBrutalflySpitAbility.class);
        TraitHandler.registerTrait("abilityAntarchyToreterrorWaterCannon", AntarchyToreterrorWaterCannonAbility.class);
        TraitHandler.registerTrait("abilityAntarchyNightmarePortal", AntarchyNightmarePortalAbility.class);
        TraitHandler.registerTrait("abilityAntarchyNightmareBite", AntarchyNightmareBiteAbility.class);
        TraitHandler.registerTrait("abilityAntarchyEmperorScorpionHarden", AntarchyEmperorScorpionHardenAbility.class);
        TraitHandler.registerTrait("abilityAntarchyHerculesCry", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyHerculesCharge", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyToreterrorSpin", AntarchyToreterrorSpinAbility.class);
        TraitHandler.registerTrait("abilityAntarchyToreterrorJumpShockwave", AntarchyToreterrorJumpShockwaveAbility.class);
        TraitHandler.registerTrait("abilityAntarchyAlphaMantisSummon", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyMantisSlash", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyKrakenGrasp", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyBasiliskGaze", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyMolewormSummon", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyMolevoreBurrowStrike", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyRollyPollyRoll", ConfigurableBridgeActionAbility.class);
    }

    private AntarchyBridgeTraits()
    {
    }
}
