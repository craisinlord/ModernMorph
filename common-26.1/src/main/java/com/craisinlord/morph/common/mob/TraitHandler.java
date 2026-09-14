package com.craisinlord.morph.common.mob;

import com.craisinlord.morph.Constants;

import com.google.gson.*;
import com.craisinlord.morph.api.mob.trait.*;
import com.craisinlord.morph.api.mob.trait.ability.*;
import com.craisinlord.morph.common.resource.ResourceHandler;
import net.minecraft.util.Util;

import java.lang.reflect.Type;
import java.util.HashMap;

public class TraitHandler
{
    public static final HashMap<String, Class<? extends Trait>> TRAITS = Util.make(new HashMap<>(), m -> {
        //Register the default traits (no fields)
        m.put("traitFallNegate", FallNegateTrait.class);
        m.put("traitFloat", FloatTrait.class);
        m.put("traitSink", SinkTrait.class);

        //These have fields
        m.put("traitStepHeight", StepHeightTrait.class);
        m.put("traitSunburn", SunburnTrait.class);

        //Register the default abilities
        m.put("abilityClimb", ClimbAbility.class);

        //These have fields
        m.put("abilityFlight", FlyAbility.class);
        m.put("abilitySlowFall", SlowFallAbility.class);
        m.put("abilityTeleport", TeleportAbility.class);
        m.put("abilityFireball", FireballAbility.class);
        m.put("abilityShootProjectile", ShootRegisteredProjectileAbility.class);
        m.put("abilityGrapple", GrappleAbility.class);
        m.put("abilityMeleeSweep", MeleeSweepAbility.class);
        m.put("abilitySpinAttack", SpinAttackAbility.class);
        m.put("abilityJumpSlam", JumpSlamAbility.class);
        m.put("abilityWard", WardAbility.class);
        m.put("abilityAreaDamage", AreaDamageAbility.class);
        m.put("abilitySelfBuff", SelfBuffAbility.class);
        m.put("abilityRoar", RoarAbility.class);
        m.put("abilitySummonMob", SummonMobAbility.class);
        m.put("abilitySelfDetonate", SelfDetonateAbility.class);
        m.put("abilityLatch", LatchAbility.class);
        m.put("abilityCurlUp", CurlUpAbility.class);
        m.put("abilityPetrify", PetrifyAbility.class);
        m.put("abilityDance", DanceAbility.class);
        m.put("abilityPortalTeleport", PortalTeleportAbility.class);
        m.put("abilityDash", DashAbility.class);
        m.put("abilityBurrow", BurrowAbility.class);
        m.put("abilityRide", RideAbility.class);
    });

    public static void registerTrait(String type, Class<? extends Trait> clz)
    {
        if(TRAITS.containsKey(type))
        {
            Constants.LOGGER.warn("We already have another Trait of type {} with class {}. This is a mod-level override so we shall acknowledge it. Overriding with class {}", type, TRAITS.get(type).getName(), clz.getName());
        }

        TRAITS.put(type, clz);
    }

    public static class TraitDeserialiser implements JsonDeserializer<Trait>, JsonSerializer<Trait>
    {
        @Override
        public Trait deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException
        {
            return _deserialize(json, typeOfT, context);
        }

        public static Trait _deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        {
            JsonObject jsonObject = (JsonObject)json;
            String type = jsonObject.get("type").getAsString();
            if(TRAITS.containsKey(type))
            {
                Trait trait = ResourceHandler.GSON.fromJson(jsonObject.toString(), TRAITS.get(type));
                if(trait != null)
                {
                    return trait;
                }
                else
                {
                    Constants.LOGGER.error("Invalid trait: " + jsonObject.toString());
                }
            }
            else
            {
                Constants.LOGGER.error("Unknown trait type: " + type);
            }
            return null;
        }

        @Override
        public JsonElement serialize(Trait src, Type typeOfSrc, JsonSerializationContext context)
        {
            return context.serialize(src);
        }
    }
}
