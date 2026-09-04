package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class IceAndFireBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityIceAndFireDragonCharge", IceAndFireDragonChargeAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireStymphalianFeathers", IceAndFireStymphalianFeatherAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireCockatriceStare", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireGorgonPetrify", IceAndFireGorgonPetrifyAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireCyclopsStomp", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireDreadLichSummon", IceAndFireDreadLichSummonAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireSirenSong", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireDeathWormLunge", ConfigurableBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityIceAndFireAmphithereWingBlast", ConfigurableBridgeActionAbility.class);
    }

    private IceAndFireBridgeTraits()
    {
    }
}
