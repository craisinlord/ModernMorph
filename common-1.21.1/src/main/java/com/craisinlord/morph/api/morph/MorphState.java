package com.craisinlord.morph.api.morph;

import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.AnimationProfile;
import com.craisinlord.morph.api.mob.MobData;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.common.mob.MobDataHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.server.level.ServerBossEvent;
import com.craisinlord.morph.mixin.IronGolemAccessor;
import com.craisinlord.morph.mixin.WalkAnimationStateAccessor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

public class MorphState implements Comparable<MorphState>
{
    public MorphVariant variant;
    private LivingEntity entInstance;
    private final Collection<ItemEntity> entInstanceDropCapture = new ArrayList<>();
    private String lastAnimationProfileState;
    public float renderedShadowSize;
    public ArrayList<Trait<?>> traits = new ArrayList<>();

    private MorphState(){}

    public MorphState(MorphVariant variant, Player player)
    {
        this.variant = variant;
        this.traits = MorphApi.getApiImpl().getTraitsForVariant(variant, player);
    }

    //For Traits
    public void activateHooks()
    {
        for(Trait<?> trait : traits)
        {
            trait.addHooks();
        }
    }
    public void deactivateHooks()
    {
        for(Trait<?> trait : traits)
        {
            trait.removeHooks();
        }
    }

    public void tick(Player player, boolean resetInventory)
    {
        LivingEntity livingInstance = getEntityInstance(player.level(), player);
        suppressBossBars(livingInstance);
        com.craisinlord.morph.platform.PlatformHelper.getInstance().setDropCapture(livingInstance, entInstanceDropCapture);
        entInstanceDropCapture.clear();

        syncInventory(livingInstance, player, true);
        
        syncEntityWithPlayer(livingInstance, player);
        
        WalkAnimationStateAccessor mobWalk = (WalkAnimationStateAccessor)livingInstance.walkAnimation;
        WalkAnimationStateAccessor playerWalk = (WalkAnimationStateAccessor)player.walkAnimation;
        mobWalk.setSpeedOld(playerWalk.getSpeedOld());
        mobWalk.setSpeed(playerWalk.getSpeed());
        mobWalk.setPosition(playerWalk.getPosition());

        livingInstance.tick();
        suppressBossBars(livingInstance);

        mobWalk.setPosition(playerWalk.getPosition());
        applyAnimationProfile(livingInstance, player);

        if(!resetInventory)
        {
            syncInventory(livingInstance, player, false);
        }
    }

    private void applyAnimationProfile(LivingEntity livingInstance, Player player)
    {
        MobData mobData = MobDataHandler.getMobData(variant.id);
        AnimationProfile profile = mobData == null ? null : mobData.animationProfile;
        if(profile != null)
        {
            lastAnimationProfileState = profile.apply(livingInstance, player, lastAnimationProfileState);
        }
        else
        {
            lastAnimationProfileState = null;
        }
    }

    @Deprecated
    public static void syncEntityVisuals(LivingEntity living, Player player)
    {
        // deprecated by speed sync in tick()
    }

    public void tickTraits()
    {
        for(Trait<?> trait : traits)
        {
            trait.doTick(1F);
        }
    }

    @Nonnull
    @Deprecated
    public LivingEntity getEntityInstance(Level level, @Nullable UUID playerId)
    {
        return getEntityInstance(level, playerId != null ? level.getPlayerByUUID(playerId) : null);
    }

    @Nonnull
    public LivingEntity getEntityInstance(Level level, @Nullable Player player)
    {
        if(entInstance == null || entInstance.level() != level)
        {
            entInstance = variant.createEntityInstance(level, player);
            suppressBossBars(entInstance);

            for(Trait<?> trait : traits)
            {
                trait.livingInstance = entInstance;
            }
        }

        return entInstance;
    }

    public CompoundTag write(CompoundTag tag)
    {
        tag.put("variant", variant.write(new CompoundTag()));
        return tag;
    }

    public void read(CompoundTag tag)
    {
        variant = MorphVariant.createFromNBT(tag.getCompound("variant"));
    }

    @Override
    public boolean equals(Object obj)
    {
        if(obj instanceof MorphState)
        {
            MorphState state = (MorphState)obj;
            return Objects.equals(variant, state.variant);
        }
        return false;
    }

    @Override
    public int compareTo(MorphState o)
    {
        return variant.compareTo(o.variant);
    }

    public static MorphState createFromNbt(CompoundTag tag)
    {
        MorphState state = new MorphState();
        state.read(tag);
        return state;
    }

    public static void syncEntityPosRotWithPlayer(LivingEntity living, Player player)
    {
        living.tickCount = player.tickCount;

        living.absMoveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        living.xo = player.xo;
        living.yo = player.yo;
        living.zo = player.zo;

        living.xOld = player.xOld;
        living.yOld = player.yOld;
        living.zOld = player.zOld;

        living.yRotO = player.yRotO;
        living.xRotO = player.xRotO;

        living.yHeadRot = player.yHeadRot;
        living.yHeadRotO = player.yHeadRotO;

        living.yBodyRot = player.yBodyRot;
        living.yBodyRotO = player.yBodyRotO;

        living.getActiveEffectsMap().clear();
    }

    public static void syncEntityWithPlayer(LivingEntity living, Player player)
    {
        syncEntityPosRotWithPlayer(living, player);

        living.setDeltaMovement(player.getDeltaMovement());

        living.horizontalCollision = player.horizontalCollision;
        living.verticalCollision = player.verticalCollision;
        living.setOnGround(player.onGround());
        living.setShiftKeyDown(player.isShiftKeyDown());
        living.setSwimming(player.isSwimming());
        living.setSprinting(player.isSprinting());

        living.setHealth(living.getMaxHealth() * (player.getHealth() / player.getMaxHealth()));
        living.hurtTime = player.hurtTime;
        living.deathTime = player.deathTime;

        living.swingTime = player.swingTime;
        living.swinging = player.swinging;
        living.swingingArm = player.swingingArm;
        living.attackAnim = player.attackAnim;
        living.oAttackAnim = player.oAttackAnim;

        Pose pose = living.getPose();
        living.setPose(player.getPose());

        if(pose != living.getPose())
        {
            living.refreshDimensions();
        }

        if(player.getSleepingPos().isPresent())
        {
            living.setSleepingPos(player.getSleepingPos().get());
        }
        else
        {
            living.stopSleeping();
        }

        living.setInvisible(player.isInvisible());

        living.setGlowingTag(player.hasGlowingTag());

        living.setRemainingFireTicks(player.getRemainingFireTicks());

        living.getActiveEffectsMap().putAll(player.getActiveEffectsMap());

        if (living instanceof IronGolem golem) {
            if (player.swingTime > 0 && player.swingTime < 10) {
                ((IronGolemAccessor)golem).setAttackAnimationTick(10 - player.swingTime);
            } else if (player.swingTime == 0) {
                ((IronGolemAccessor)golem).setAttackAnimationTick(0);
            }
        }

        specialEntityPlayerSync(living, player);
    }

    public static void specialEntityPlayerSync(LivingEntity living, Player player)
    {
        for(BiConsumer<LivingEntity, Player> consumer : MorphApi.getApiImpl().getModPlayerMorphSyncConsumers())
        {
            consumer.accept(living, player);
        }
    }

    private static void suppressBossBars(LivingEntity living)
    {
        Class<?> current = living.getClass();
        while(current != null)
        {
            for(Field field : current.getDeclaredFields())
            {
                if(!ServerBossEvent.class.isAssignableFrom(field.getType()))
                {
                    continue;
                }

                try
                {
                    field.setAccessible(true);
                    ServerBossEvent bossEvent = (ServerBossEvent)field.get(living);
                    if(bossEvent != null)
                    {
                        bossEvent.setVisible(false);
                        bossEvent.removeAllPlayers();
                    }
                }
                catch(ReflectiveOperationException | RuntimeException ignored)
                {
                }
            }
            current = current.getSuperclass();
        }
    }

    public static void syncInventory(LivingEntity living, Player player, boolean reset)
    {
        if(living instanceof Player)
        {
            Player Player = (Player)living;

            for(EquipmentSlot value : EquipmentSlot.values())
            {
                boolean shouldReset = reset && (value == EquipmentSlot.MAINHAND || value == EquipmentSlot.OFFHAND);
                if(!ItemStack.isSameItemSameComponents(living.getItemBySlot(value), shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value)))
                {
                    ItemStack copy = shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value).copy();
                    if (value == EquipmentSlot.MAINHAND) {
                        Player.getInventory().items.set(Player.getInventory().selected, copy);
                    } else if (value == EquipmentSlot.OFFHAND) {
                        Player.getInventory().offhand.set(0, copy);
                    } else if (value.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                        Player.getInventory().armor.set(value.getIndex(), copy);
                    }
                }
            }
        }
        else
        {
            for(EquipmentSlot value : EquipmentSlot.values())
            {
                boolean shouldReset = reset && (value == EquipmentSlot.MAINHAND || value == EquipmentSlot.OFFHAND);
                if(!ItemStack.isSameItemSameComponents(living.getItemBySlot(value), shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value)))
                {
                    living.setItemSlot(value, shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value).copy());
                }
            }
        }

        if(player.isUsingItem())
        {
            if(player.getUseItemRemainingTicks() == 1)
            {
                InteractionHand InteractionHand = player.getUsedItemHand();
                living.startUsingItem(InteractionHand);
            }
        }
        else
        {
            living.stopUsingItem();
        }
    }
}
