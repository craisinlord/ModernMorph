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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    // addAdditionalSaveData is abstract so cant inject it, saveWithoutId works tho
    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void morph$writePersistentData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir)
    {
        if (morph$persistentData != null && !morph$persistentData.isEmpty())
        {
            tag.put("MorphPersistentData", morph$persistentData);
        }
        if (morph$morphInfo != null)
        {
            tag.put("MorphInfo", morph$morphInfo.write(new CompoundTag()));
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void morph$readPersistentData(CompoundTag tag, CallbackInfo ci)
    {
        if (tag.contains("MorphPersistentData"))
        {
            morph$persistentData = tag.getCompound("MorphPersistentData");
        }
        if (tag.contains("MorphInfo") && (Object)this instanceof Player player)
        {
            MorphInfoImpl info = new MorphInfoImpl(player);
            info.read(tag.getCompound("MorphInfo"));
            morph$morphInfo = info;
        }
    }

    @Inject(method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
    private void morph$captureSpawnAtLocation(ItemStack stack, float offsetY, CallbackInfoReturnable<ItemEntity> cir)
    {
        if (morph$dropCapture == null)
        {
            return;
        }
        if (stack.isEmpty())
        {
            cir.setReturnValue(null);
            return;
        }
        Entity self = (Entity)(Object)this;
        ItemEntity itemEntity = new ItemEntity(self.level(), self.getX(), self.getY() + offsetY, self.getZ(), stack);
        itemEntity.setDefaultPickUpDelay();
        morph$dropCapture.add(itemEntity);
        cir.setReturnValue(itemEntity);
    }
}
