package com.craisinlord.morph.mixin;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import com.craisinlord.morph.fabric.PersistentDataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(Entity.class)
public abstract class FabricEntityPersistentDataMixin implements PersistentDataHolder
{
    @Unique
    private CompoundTag morph$persistentData;

    @Unique
    private Collection<ItemEntity> morph$dropCapture;

    @Unique
    private MorphInfo morph$morphInfo;

    @Override
    public CompoundTag morph$getPersistentData()
    {
        if (morph$persistentData == null)
        {
            morph$persistentData = new CompoundTag();
        }
        return morph$persistentData;
    }

    @Override
    public void morph$setDropCapture(Collection<ItemEntity> dropCapture)
    {
        this.morph$dropCapture = dropCapture;
    }

    @Override
    public MorphInfo morph$getMorphInfo()
    {
        if (morph$morphInfo == null)
        {
            morph$morphInfo = new MorphInfoImpl((Player)(Object)this);
        }
        return morph$morphInfo;
    }

}
