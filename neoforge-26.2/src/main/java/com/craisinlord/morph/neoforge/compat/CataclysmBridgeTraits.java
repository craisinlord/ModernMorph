package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.mob.TraitHandler;

final class CataclysmBridgeTraits
{
    static void register()
    {
        TraitHandler.registerTrait("abilityCataclysmProjectile", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmAction", CataclysmBridgeActionAbility.class);
        TraitHandler.registerTrait("abilityCataclysmHarbingerLaser", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmLeviathanAbyssBlast", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmIgnisFireball", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmMonstrosityBomb", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmWitherMissile", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmSpear", CataclysmProjectileAbility.class);
        TraitHandler.registerTrait("abilityCataclysmMeleeAction", CataclysmBridgeActionAbility.class);
    }

    private CataclysmBridgeTraits()
    {
    }
}
