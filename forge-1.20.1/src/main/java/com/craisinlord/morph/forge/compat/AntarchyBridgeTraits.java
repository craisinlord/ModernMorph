package com.craisinlord.morph.forge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

// most of these just use the generic bridge ability, only the toreterror ones needed their own
final class AntarchyBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityAntarchySpitBugSpit", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyLucidBoltBurst", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyBrutalflySpit", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyToreterrorWaterCannon", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyNightmarePortal", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyNightmareBite", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityAntarchyEmperorScorpionHarden", ConfigurableBridgeActionAbility.class);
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

