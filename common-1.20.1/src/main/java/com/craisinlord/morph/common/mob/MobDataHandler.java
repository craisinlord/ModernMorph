package com.craisinlord.morph.common.mob;

import com.craisinlord.morph.Constants;

import com.craisinlord.morph.api.mob.MobData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class MobDataHandler
{
    private static final HashMap<ResourceLocation, MobData> MOB_DATA = new HashMap<>();
    private static final HashMap<ResourceLocation, MobData> MOB_DATA_FROM_MODS = new HashMap<>();

    public static void setMobData(Map<ResourceLocation, MobData> data)
    {
        MOB_DATA.clear();
        MOB_DATA.putAll(data);
        readdModMobData();
    }

    public static void registerMobData(ResourceLocation rl, MobData data)
    {
        MOB_DATA_FROM_MODS.put(rl, data);

        if(MOB_DATA.containsKey(rl))
        {
            Constants.LOGGER.warn("We already have another Mob Data for {}. This is a mod-level override so we shall acknowledge it.", rl.toString());
        }

        MOB_DATA.put(rl, data);
    }

    private static void readdModMobData()
    {
        MOB_DATA.putAll(MOB_DATA_FROM_MODS);
    }

    @Nullable
    public static MobData getMobData(ResourceLocation rl)
    {
        return MOB_DATA.get(rl);
    }

    @Nullable
    public static MobData getMobData(LivingEntity living)
    {
        return getMobData(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()));
    }
}
