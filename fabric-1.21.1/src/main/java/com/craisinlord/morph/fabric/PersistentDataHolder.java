package com.craisinlord.morph.fabric;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Collection;

public interface PersistentDataHolder
{
    CompoundTag morph$getPersistentData();

    default void morph$setDropCapture(Collection<ItemEntity> dropCapture)
    {
        throw new UnsupportedOperationException("morph$setDropCapture is only implemented on LivingEntity");
    }

    default com.craisinlord.morph.api.morph.MorphInfo morph$getMorphInfo()
    {
        throw new UnsupportedOperationException("morph$getMorphInfo is only implemented on Player");
    }
}
