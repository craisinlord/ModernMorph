package com.craisinlord.morph.forge.compat;

import com.craisinlord.morph.api.mob.trait.ability.Ability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

public abstract class BridgeAbility<T extends BridgeAbility<T>> extends Ability<T>
{
    public Integer cooldown;
    public String cooldownItemId;
    public Boolean holdToUse;
    public String animControllerName;
    public String animName;
    public String soundEventId;
    public Double soundVolume;
    public Double soundPitch;

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 40;
        if(soundVolume == null) soundVolume = 1.0D;
        if(soundPitch == null) soundPitch = 1.0D;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public final void onAction(boolean isDown)
    {
        if(!(player instanceof ServerPlayer serverPlayer))
        {
            return;
        }

        if(Boolean.TRUE.equals(holdToUse) && !isDown)
        {
            onRelease(serverPlayer);
            return;
        }

        if(!isDown)
        {
            return;
        }

        Item cooldownItem = getCooldownItem();
        if(serverPlayer.getCooldowns().isOnCooldown(cooldownItem))
        {
            return;
        }

        if(use(serverPlayer))
        {
            triggerConfiguredAnimation();
            playConfiguredSound(serverPlayer);
            if(!Boolean.TRUE.equals(holdToUse))
            {
                serverPlayer.getCooldowns().addCooldown(cooldownItem, cooldown);
            }
        }
    }

    protected abstract boolean use(ServerPlayer player);

    protected void onRelease(ServerPlayer player)
    {
    }

    protected void copyBridgeFieldsTo(BridgeAbility<?> ability)
    {
        ability.cooldown = this.cooldown;
        ability.cooldownItemId = this.cooldownItemId;
        ability.holdToUse = this.holdToUse;
        ability.animControllerName = this.animControllerName;
        ability.animName = this.animName;
        ability.soundEventId = this.soundEventId;
        ability.soundVolume = this.soundVolume;
        ability.soundPitch = this.soundPitch;
        ability.slot = this.slot;
        ability.useCost = this.useCost;
        ability.upgradeFor = this.upgradeFor;
        ability.purchaseCost = this.purchaseCost;
        ability.hidden = this.hidden;
    }

    protected void triggerConfiguredAnimation()
    {
        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "main_controller" : animControllerName, animName);
        }
    }

    protected void playConfiguredSound(ServerPlayer player)
    {
        SoundEvent sound = resolveSound(soundEventId);
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, soundVolume.floatValue(), soundPitch.floatValue());
        }
    }

    protected SoundEvent resolveSound(String soundId)
    {
        return soundId == null ? null : BuiltInRegistries.SOUND_EVENT.getOptional(new ResourceLocation(soundId)).orElse(null);
    }

    protected Item getCooldownItem()
    {
        if(cooldownItemId != null)
        {
            Optional<Item> item = BuiltInRegistries.ITEM.getOptional(new ResourceLocation(cooldownItemId));
            if(item.isPresent())
            {
                return item.get();
            }
        }
        return Items.NETHER_STAR;
    }

    protected void startCooldown()
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.getCooldowns().addCooldown(getCooldownItem(), cooldown);
        }
    }

    protected LivingEntity getLookTarget(ServerPlayer player, double range, double inflate)
    {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = start.add(look.scale(range));
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(inflate);
        Predicate<net.minecraft.world.entity.Entity> predicate = entity -> entity instanceof LivingEntity living
                && living != player
                && living.isAlive()
                && EntitySelector.NO_SPECTATORS.test(entity);
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player.level(), player, start, end, box, predicate);
        return hit != null && hit.getType() == HitResult.Type.ENTITY && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    protected void setNativeAnimation(Object nativeEntity, String animationFieldName)
    {
        if(nativeEntity == null || animationFieldName == null)
        {
            return;
        }
        try
        {
            Field field = findField(nativeEntity.getClass(), animationFieldName);
            Object animation = field.get(null);
            for(Method method : nativeEntity.getClass().getMethods())
            {
                if(method.getName().equals("setAnimation") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(animation))
                {
                    method.invoke(nativeEntity, animation);
                    return;
                }
            }
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    protected void syncNativeState(ServerPlayer player, com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op... ops)
    {
        com.craisinlord.morph.Morph.channel.sendToPlayersTrackingEntityAndSelf(
                new com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState(player.getId(), ops), player);
    }

    protected Object invokeNativeMethod(Object nativeEntity, String methodName, Class<?>[] parameterTypes, Object... args)
    {
        if(nativeEntity == null || methodName == null)
        {
            return null;
        }
        try
        {
            Method method = findMethod(nativeEntity.getClass(), methodName, parameterTypes);
            return method.invoke(nativeEntity, args);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
            return null;
        }
    }

    private Field findField(Class<?> owner, String name) throws NoSuchFieldException
    {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                Field field = current.getDeclaredField(name);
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

    private Method findMethod(Class<?> owner, String name, Class<?>... parameterTypes) throws NoSuchMethodException
    {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                Method method = current.getDeclaredMethod(name, parameterTypes);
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

    @Override
    public boolean isActive()
    {
        return true;
    }
}

