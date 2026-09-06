package com.craisinlord.morph.common.morph;

import com.craisinlord.morph.Constants;

import com.google.common.base.Splitter;
import com.mojang.authlib.GameProfile;
import com.craisinlord.morph.ichunutil.common.config.ConfigBase;
import com.craisinlord.morph.ichunutil.common.entity.util.EntityHelper;
import com.craisinlord.morph.api.IApi;
import com.craisinlord.morph.api.biomass.BiomassUpgrade;
import com.craisinlord.morph.api.biomass.BiomassUpgradeInfo;
import com.craisinlord.morph.api.event.MorphEvent;
import com.craisinlord.morph.api.mob.MobData;
import com.craisinlord.morph.api.mob.nbt.NbtModifier;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.api.mob.trait.ability.Ability;
import com.craisinlord.morph.api.morph.AttributeConfig;
import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.api.morph.MorphState;
import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.common.biomass.BiomassUpgradeHandler;
import com.craisinlord.morph.common.biomass.Upgrades;
import com.craisinlord.morph.common.mob.MobDataHandler;
import com.craisinlord.morph.common.mob.TraitHandler;
import com.craisinlord.morph.common.mode.MorphMode;
import com.craisinlord.morph.common.mode.MorphModeType;
import com.craisinlord.morph.common.morph.nbt.NbtHandler;
import com.craisinlord.morph.common.morph.save.MorphSavedData;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.mixin.AbstractHorseEntityInvokerMixin;
import com.craisinlord.morph.mixin.LlamaEntityInvokerMixin;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MorphHandler implements IApi
{
    public static final Splitter ON_SEMI_COLON = Splitter.on(";").trimResults().omitEmptyStrings();
    private static final ResourceLocation TEX_MORPH_SKIN = new ResourceLocation("morph", "textures/skin/morphskin.png"); //call the getter.

    private static final ArrayList<BiConsumer<LivingEntity, CompoundTag>> VARIANT_SPECIAL_TAG_SETTERS = Util.make(new ArrayList<>(), list -> {
        list.add((living, tag) -> {
            if(living instanceof AgeableMob) //ForcedAge is only called when eating, useless for keeping a mob a baby.
            {
                tag.putInt("Age", living.isBaby() ? -24000 : 0);
            }
        });
        list.add((living, tag) -> {
            if(living instanceof Panda)
            {
                Panda panda = (Panda)living;

                if(!panda.getMainGene().isRecessive()) //if main gene not recessive
                {
                    tag.putString("HiddenGene", "normal");
                }
                else if(panda.getMainGene() != panda.getHiddenGene())//main gene is recessive, check hidden gene, if not equal, panda is normal
                {
                    tag.putString("MainGene", "normal");
                    tag.putString("HiddenGene", "normal");
                }
            }
        });
        list.add((living, tag) -> {
            if(living instanceof WitherBoss)
            {
                int i = ((WitherBoss)living).getInvulnerableTicks();
                tag.putInt("Invul", i > 0 && (i > 80 || i / 5 % 2 != 1) ? 100000000 : 0);
            }
        });
        list.add((living, tag) -> {
            if(living instanceof NeutralMob neutralMob)
            {
                tag.putInt("AngerTime", neutralMob.isAngry() ? 100000000 : 0);
            }
        });
        list.add((living, tag) -> {
            if(isNamedClassOrSubclass(living, "com.iafenvoy.iceandfire.entity.DragonBaseEntity")
                    || isNamedClassOrSubclass(living, "com.iafenvoy.iceandfire.entity.EntityDragonBase"))
            {
                copyIntTagFromMethod(living, tag, "getHunger", "Hunger");
                copyIntTagFromMethod(living, tag, "getAgeInTicks", "AgeTicks");
                copyBooleanTagFromMethod(living, tag, "isMale", "Gender");
                copyStringTagFromMethod(living, tag, "getVariant", "Variant");
                copyBooleanTagFromMethod(living, tag, "isBreathingFire", "FireBreathing");
                copyBooleanTagFromMethod(living, tag, "isHovering", "Hovering");
                copyBooleanTagFromMethod(living, tag, "isFlying", "Flying");
                copyIntTagFromMethod(living, tag, "getDeathStage", "DeathStage");
            }
            else if(isNamedClassOrSubclass(living, "com.iafenvoy.iceandfire.entity.HippogryphEntity")
                    || isNamedClassOrSubclass(living, "com.iafenvoy.iceandfire.entity.EntityHippogryph"))
            {
                copyStringTagFromMethod(living, tag, "getVariant", "Variant");
                copyBooleanTagFromMethod(living, tag, "isChested", "Chested");
                copyBooleanTagFromMethod(living, tag, "isSaddled", "Saddled");
                copyBooleanTagFromMethod(living, tag, "isHovering", "Hovering");
                copyBooleanTagFromMethod(living, tag, "isFlying", "Flying");
                copyIntTagFromMethod(living, tag, "getArmorValue", "Armor");
                copyIntTagFromField(living, tag, "feedings", "Feedings");
            }
        });
    });

    private static final ArrayList<BiConsumer<LivingEntity, CompoundTag>> VARIANT_SPECIAL_TAG_READERS = Util.make(new ArrayList<>(), list -> {
        list.add((living, tag) -> {
            if(living.level().isClientSide && living instanceof EnderDragon)
            {
                ((EnderDragon)living).setNoAi(false);
                ((EnderDragon)living).getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            }
        });
        list.add((living, tag) -> {
            if(living instanceof NeutralMob neutralMob)
            {
                neutralMob.setRemainingPersistentAngerTime(tag.getInt("AngerTime")); //TODO this is fixed in 1.17
            }
        });
        list.add((living, tag) -> {
            if(living instanceof Llama)
            {
                //From LlamaEntity.func_230275_fc_
                ((AbstractHorseEntityInvokerMixin)living).callSetFlag(4, !((AbstractHorseEntityInvokerMixin)living).getInventory().getItem(0).isEmpty());
                //Taken from LlamaEntity.getCarpetColor
                // Block block = Block.byItem(((AbstractHorseEntityInvokerMixin)living).getInventory().getItem(1).getItem());
                // ((LlamaEntityInvokerMixin)living).callSetVariant(...); // Mapping from block color to variant might be needed or just skip
            }
        });
    });

    private static final ArrayList<BiConsumer<LivingEntity, Player>> PLAYER_MORPH_SYNC_FUNCTIONS = Util.make(new ArrayList<>(), list -> {
        list.add((living, player) -> {
            if(Morph.configServer.silentMorphs)
            {
                living.setSilent(true);
            }
        });
        list.add((living, player) -> {
            if(living instanceof AgeableMob)
            {
                ((AgeableMob)living).setAge(living.isBaby() ? -24000 : 0);
            }
        });
        list.add((living, player) -> {
            if(living instanceof EnderDragon)
            {
                ((EnderDragon)living).dragonDeathTime = player.deathTime * 10;
            }
        });
        list.add((living, player) -> {
            if(living instanceof Mob mob)
            {
                mob.setLeftHanded(player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT);
                mob.setAggressive(player.isUsingItem());
            }
        });
        list.add((living, player) -> {
            if(living instanceof Player morphedPlayer)
            {
                morphedPlayer.setMainArm(player.getMainArm());
            }
        });
        list.add((living, player) -> {
            if(living instanceof NeutralMob neutralMob)
            {
                neutralMob.setRemainingPersistentAngerTime(neutralMob.isAngry() ? 1000 : 0);
            }
        });
        list.add((living, player) -> {
            if(living instanceof Squid squid)
            {
                boolean inWater = player.isInWaterOrBubble();
                setBooleanFieldIfPresent(squid, "wasTouchingWater", inWater);

                if(inWater)
                {
                    Vec3 motion = player.getDeltaMovement();
                    Vec3 swimVec = motion.lengthSqr() > 1.0E-5D ? motion.normalize().scale(Math.max(0.12D, Math.min(0.35D, motion.length() * 2.5D))) : Vec3.ZERO;
                    squid.setMovementVector((float)swimVec.x, (float)swimVec.y, (float)swimVec.z);
                }
                else
                {
                    squid.setMovementVector(0F, 0F, 0F);
                }
            }
        });
    });

    private MorphMode currentMode = new com.craisinlord.morph.common.mode.ClassicMode();
    private MorphSavedData saveData;

    public void handleMurderEvent(ServerPlayer player, LivingEntity living)
    {
        if (currentMode == null) {
            currentMode = new com.craisinlord.morph.common.mode.ClassicMode();
        }
        currentMode.handleMurderEvent(player, living);
    }

    public void setMorphMode(MorphModeType type)
    {
        currentMode = type.createMode();
    }

    public void setSaveData(MorphSavedData data)
    {
        saveData = data;
    }

    public MorphSavedData getSaveData()
    {
        return saveData;
    }

    public PlayerMorphData getPlayerMorphData(Player player)
    {
        if(player.level().isClientSide)
        {
            return Morph.clientPlayerMorphData;
        }
        return saveData.playerMorphs.computeIfAbsent(player.getGameProfile().getId(), k -> new PlayerMorphData(player.getGameProfile().getId()));
    }

    //API overrides
    public static final MorphHandler INSTANCE = new MorphHandler();

    @Nonnull
    @Override
    public GameProfile getGameProfile(UUID uuid, String name)
    {
        GameProfile profile = IApi.super.getGameProfile(uuid, name);
        if(profile.getName() == null)
        {
            profile = new GameProfile(uuid != null ? uuid : net.minecraft.Util.NIL_UUID, "No Profile :(");
        }
        return profile;
    }

    @Override
    public String getMorphModeName()
    {
        return currentMode != null ? currentMode.getModeName() : IApi.super.getMorphModeName();
    }

    @Override
    public void spawnAnimation(Player player, LivingEntity living, boolean isMorphAcquisition)
    {
        Morph.channel.sendToPlayersTrackingEntityAndSelf(new com.craisinlord.morph.common.packet.PacketAcquisition(player.getId(), living.getId(), isMorphAcquisition), player);
    }

    //Morph overrides
    @Override
    @Nonnull
    public MorphInfo getMorphInfo(Player player)
    {
        return com.craisinlord.morph.platform.PlatformHelper.getInstance().getMorphInfo(player);
    }

    @Override
    public boolean canShowMorphSelector(Player player)
    {
        return currentMode != null ? currentMode.canShowMorphSelector(player) : IApi.super.canShowMorphSelector(player);
    }

    @Override
    public boolean canMorph(Player player)
    {
        return currentMode != null && currentMode.canMorph(player);
    }

    @Override
    public boolean canAcquireMorph(Player player, LivingEntity living)
    {
        return currentMode != null ? currentMode.canAcquireMorph(player, living, createVariant(living)) : IApi.super.canAcquireMorph(player, living);
    }

    @Override
    @Nullable
    public MorphVariant createVariant(LivingEntity living)
    {
        boolean isPlayer = living instanceof Player;
        if(isPlayer)
        {
            MorphInfo morphInfo = getMorphInfo((Player)living);
            if(morphInfo.isMorphed())
            {
                if(morphInfo.getMorphProgress(1F) < 1F) //mid morph, no variant!
                {
                    return null;
                }

                living = morphInfo.getActiveMorphEntity(); //set the living into the morph the player is playing as right now.
            }
        }

        for(Pattern p : Morph.configServer.disabledMobsID)
        {
            Matcher m = p.matcher(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).toString());
            if(m.matches())
            {
                return null;
            }
        }

        MobData data = MobDataHandler.getMobData(living);
        if(data != null && data.disableAcquiringMorph != null && data.disableAcquiringMorph)
        {
            return null;
        }

        isPlayer = living instanceof Player;
        if(!living.getType().canSerialize() && !isPlayer)
        {
            return null;
        }

        MorphVariant variant = new MorphVariant(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()));

        if(isPlayer)
        {
            variant.thisVariant = new MorphVariant.Variant();
            variant.thisVariant.playerUUID = ((Player)living).getGameProfile().getId();
        }
        else
        {
            CompoundTag tag = new CompoundTag();//TODO glint MobEffect for ability??

            //Remove the item from the mob first as it affects their attributes
            EnumMap<EquipmentSlot, ItemStack> livingItems = new EnumMap<>(EquipmentSlot.class);
            for(EquipmentSlot value : EquipmentSlot.values())
            {
                ItemStack item = living.getItemBySlot(value);
                if(item != ItemStack.EMPTY)
                {
                    livingItems.put(value, item);
                    living.setItemSlot(value, ItemStack.EMPTY);
                }
            }
            // living.collectEquipmentChanges();

            //Write the supported attributes to our Morph NBT
            variant.writeSupportedAttributes(living);

            //Replace the mob's items
            livingItems.forEach(living::setItemSlot);
            // living.collectEquipmentChanges();

            //write the default info
            MorphVariant.writeDefaults(living, tag);

            living.saveWithoutId(tag);
            //we have the default info

            //time to apply the NBT modifiers
            NbtModifier nbtModifier = NbtHandler.getModifierFor(living);
            nbtModifier.apply(tag);

            writeSpecialTags(living, tag);

            //Clean empty tags
            NbtHandler.removeEmptyCompoundTags(tag);

            variant.setLiving(tag);

            variant.thisVariant = new MorphVariant.Variant();
        }

        return variant;
    }

    private void writeSpecialTags(LivingEntity living, CompoundTag tag)
    {
        for(BiConsumer<LivingEntity, CompoundTag> consumer : VARIANT_SPECIAL_TAG_SETTERS)
        {
            consumer.accept(living, tag);
        }
    }

    @Override
    public boolean acquireMorph(ServerPlayer player, MorphVariant variant)
    {
        PlayerMorphData playerMorphData = MorphHandler.INSTANCE.getPlayerMorphData(player);
        if(!playerMorphData.containsVariant(variant))
        {
            for(Pattern p : Morph.configServer.disabledMobsID)
            {
                Matcher m = p.matcher(variant.id.toString());
                if(m.matches())
                {
                    return false;
                }
            }

            if(MorphEvent.Acquire.post(player, variant).isCanceled()) return false;

            MorphVariant parentVariant = playerMorphData.addVariant(variant);

            Morph.channel.sendTo(new com.craisinlord.morph.common.packet.PacketUpdateMorph(parentVariant.write(new CompoundTag())), player);

            saveData.setDirty();

            return true;
        }
        return false;
    }

    @Override
    public boolean morphTo(ServerPlayer player, MorphVariant variant)
    {
        MorphInfo info = MorphHandler.INSTANCE.getMorphInfo(player);

        if(MorphEvent.Morph.post(player, variant).isCanceled()) return false;

        info.setNextState(new MorphState(variant, player), Math.max(1, currentMode.getMorphingDuration(player)));

        Morph.channel.sendToPlayersTrackingEntityAndSelf(new com.craisinlord.morph.common.packet.PacketMorphInfo(player.getId(), info.write(new CompoundTag())), player);

        return true;
    }

    @Override
    public boolean demorph(ServerPlayer player)
    {
        MorphVariant variant = MorphVariant.createPlayerMorph(player.getGameProfile().getId(), true);
        variant.thisVariant.identifier = MorphVariant.IDENTIFIER_DEFAULT_PLAYER_STATE;
        return morphTo(player, variant);
    }

    @Override
    public Map<ResourceLocation, AttributeConfig> getSupportedAttributes()
    {
        if(Morph.configServer != null && Morph.configServer.supportedAttributesMap.isEmpty())
        {
            Constants.LOGGER.warn("[MorphAttr] supportedAttributesMap is empty! Forcing a parse.");
            Morph.configServer.onConfigLoaded();
        }
        return Morph.configServer != null ? Morph.configServer.supportedAttributesMap : Collections.emptyMap();
    }

    @Nullable
    @Override
    public LivingEntity getActiveMorphEntity(Player player)
    {
        return getMorphInfo(player).getActiveMorphEntity();
    }

    public boolean isMorphGhost(net.minecraft.world.entity.Entity entity)
    {
        return entity != null && com.craisinlord.morph.platform.PlatformHelper.getInstance().getPersistentData(entity).contains(MorphVariant.NBT_PLAYER_ID);
    }

    @Override
    public boolean isEntityAMorph(LivingEntity living)
    {
        return isMorphGhost(living);
    }

    @Nullable
    @Override
    public UUID getUuidOfPlayerForMorph(LivingEntity living)
    {
        return isMorphGhost(living) ? com.craisinlord.morph.platform.PlatformHelper.getInstance().getPersistentData(living).getUUID(MorphVariant.NBT_PLAYER_ID) : null;
    }

    @Nonnull
    @Override
    public ResourceLocation getMorphSkinTexture()
    {
        return TEX_MORPH_SKIN;
    }

    @Override
    public List<BiConsumer<LivingEntity, Player>> getModPlayerMorphSyncConsumers()
    {
        return PLAYER_MORPH_SYNC_FUNCTIONS;
    }

    @Override
    public List<BiConsumer<LivingEntity, CompoundTag>> getVariantNbtTagSetters()
    {
        return VARIANT_SPECIAL_TAG_SETTERS;
    }

    @Override
    public List<BiConsumer<LivingEntity, CompoundTag>> getVariantNbtTagReaders()
    {
        return VARIANT_SPECIAL_TAG_READERS;
    }

    @Override
    public void registerMobData(@Nonnull ResourceLocation rl, @Nonnull MobData data)
    {
        MobDataHandler.registerMobData(rl, data);
    }

    @Override
    public void registerTrait(@Nonnull String type, @Nonnull Class<? extends Trait> clz)
    {
        TraitHandler.registerTrait(type, clz);
    }

    @Override
    public ArrayList<Trait<?>> getTraitsForVariant(MorphVariant variant, Player player)
    {
        return currentMode != null ? currentMode.getTraitsForVariant(player, variant) : IApi.super.getTraitsForVariant(variant, player);
    }

    @Override
    public boolean canUseAbility(Player player, Ability<?> ability)
    {
        return currentMode != null ? currentMode.canUseAbility(player, ability) : IApi.super.canUseAbility(player, ability);
    }

    //Biomass overrides
    @Override
    public boolean hasUnlockedBiomass(Player player)
    {
        return currentMode != null ? currentMode.hasUnlockedBiomass(player) : IApi.super.hasUnlockedBiomass(player);
    }

    @Override
    public boolean canAcquireBiomass(Player player, LivingEntity living)
    {
        return currentMode != null ? currentMode.canAcquireBiomass(player, living) : IApi.super.canAcquireBiomass(player, living);
    }

    @Override
    public double getBiomassAmount(Player player, LivingEntity living)
    {
        return currentMode != null ? currentMode.getBiomassAmount(player, living) :  IApi.super.getBiomassAmount(player, living);
    }

    @Nullable
    @Override
    public BiomassUpgradeInfo getBiomassUpgradeInfo(@Nullable String entityId, String id)
    {
        if(entityId == null)
        {
            return BiomassUpgradeHandler.BIOMASS_UPGRADES.get(id);
        }
        return null;
    }

    @Nullable
    @Override
    public BiomassUpgrade getBiomassUpgrade(Player player, String id)
    {
        return getPlayerMorphData(player).getBiomassUpgrade(id);
    }

    public double getBiomassUpgradeValue(Player player, String id)
    {
        BiomassUpgrade biomassUpgrade = getBiomassUpgrade(player, id);
        if(biomassUpgrade != null)
        {
            return biomassUpgrade.getValue();
        }
        return 0D;
    }

    public void setBiomassAmount(ServerPlayer player, double value)
    {
        PlayerMorphData playerMorphData = getPlayerMorphData(player);
        playerMorphData.biomass = value;
        saveData.setDirty();

        Morph.channel.sendTo(new com.craisinlord.morph.common.packet.PacketUpdateBiomassValue(playerMorphData.biomass), player);
    }

    public void addBiomassAmount(ServerPlayer player, double value)
    {
        PlayerMorphData playerMorphData = getPlayerMorphData(player);
        double cap = getBiomassUpgradeValue(player, Upgrades.ID_BIOMASS_CAPACITY) + getBiomassUpgradeValue(player, Upgrades.ID_BIOMASS_CRITICAL_CAPACITY);
        if(playerMorphData.biomass + value > cap)
        {
            value = cap - playerMorphData.biomass;
        }

        playerMorphData.biomass += value;

        saveData.setDirty();

        Morph.channel.sendTo(new com.craisinlord.morph.common.packet.PacketUpdateBiomassValue(playerMorphData.biomass), player);
    }

    //TODO a use biomass function

    public boolean isPlayerAllowed(@Nonnull Player player, @Nonnull ConfigBase.FilterType type, @Nonnull List<String> names)
    {
        return (type == ConfigBase.FilterType.ALLOW) == names.contains(player.getGameProfile().getName());
    }

    private static boolean isNamedClassOrSubclass(LivingEntity living, String className)
    {
        Class<?> current = living.getClass();
        while(current != null)
        {
            if(className.equals(current.getName()))
            {
                return true;
            }
            current = current.getSuperclass();
        }
        return false;
    }

    private static void copyIntTagFromMethod(LivingEntity living, CompoundTag tag, String methodName, String key)
    {
        Object value = invokeNoArgMethod(living, methodName);
        if(value instanceof Integer intValue)
        {
            tag.putInt(key, intValue);
        }
    }

    private static void copyBooleanTagFromMethod(LivingEntity living, CompoundTag tag, String methodName, String key)
    {
        Object value = invokeNoArgMethod(living, methodName);
        if(value instanceof Boolean boolValue)
        {
            tag.putBoolean(key, boolValue);
        }
    }

    private static void copyStringTagFromMethod(LivingEntity living, CompoundTag tag, String methodName, String key)
    {
        Object value = invokeNoArgMethod(living, methodName);
        if(value instanceof String stringValue && !stringValue.isEmpty())
        {
            tag.putString(key, stringValue);
        }
    }

    private static void copyIntTagFromField(LivingEntity living, CompoundTag tag, String fieldName, String key)
    {
        try
        {
            java.lang.reflect.Field field = findField(living.getClass(), fieldName);
            tag.putInt(key, field.getInt(living));
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static Object invokeNoArgMethod(LivingEntity living, String methodName)
    {
        try
        {
            return findMethod(living.getClass(), methodName).invoke(living);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
            return null;
        }
    }

    private static void setBooleanFieldIfPresent(Object instance, String fieldName, boolean value)
    {
        try
        {
            findField(instance.getClass(), fieldName).setBoolean(instance, value);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static java.lang.reflect.Field findField(Class<?> owner, String name) throws NoSuchFieldException
    {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                java.lang.reflect.Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            }
            catch(NoSuchFieldException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static java.lang.reflect.Method findMethod(Class<?> owner, String name) throws NoSuchMethodException
    {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                java.lang.reflect.Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            }
            catch(NoSuchMethodException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }
}

