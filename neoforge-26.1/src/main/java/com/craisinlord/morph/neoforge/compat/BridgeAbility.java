package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.api.mob.trait.ability.Ability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public abstract class BridgeAbility<T extends BridgeAbility<T>> extends Ability<T>
{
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

        if(isOnCooldown())
        {
            sendCooldownMessage();
            return;
        }

        if(use(serverPlayer))
        {
            triggerConfiguredAnimation();
            playConfiguredSound(serverPlayer);
            if(!Boolean.TRUE.equals(holdToUse))
            {
                startCooldown();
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
        return soundId == null ? null : BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.parse(soundId)).orElse(null);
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
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player, start, end, box, predicate, range * range);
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

    protected Optional<EntityType<?>> resolveEntityType(String entityId)
    {
        return entityId == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(entityId));
    }

    protected Entity createEntity(String entityId, ServerLevel level, EntitySpawnReason spawnReason)
    {
        return resolveEntityType(entityId)
                .map(type -> type.create(level, spawnReason))
                .orElse(null);
    }

    protected void positionEntity(Object entity, double x, double y, double z)
    {
        invokeAny(entity, new String[] { "setPos", "setPosRaw" }, new Class<?>[] { double.class, double.class, double.class }, x, y, z);
    }

    protected void orientEntity(Object entity, float yRot, float xRot)
    {
        invokeAny(entity, new String[] { "setYRot" }, new Class<?>[] { float.class }, yRot);
        invokeAny(entity, new String[] { "setXRot" }, new Class<?>[] { float.class }, xRot);
    }

    protected void moveEntity(Object entity, double x, double y, double z, float yRot, float xRot)
    {
        if(!invokeAny(entity, new String[] { "moveTo", "snapTo" }, new Class<?>[] { double.class, double.class, double.class, float.class, float.class }, x, y, z, yRot, xRot))
        {
            positionEntity(entity, x, y, z);
            orientEntity(entity, yRot, xRot);
        }
    }

    protected void setEntityDeltaMovement(Object entity, Vec3 movement)
    {
        if(!invokeAny(entity, new String[] { "setDeltaMovement" }, new Class<?>[] { Vec3.class }, movement))
        {
            invokeAny(entity, new String[] { "shoot" }, new Class<?>[] { double.class, double.class, double.class, float.class, float.class },
                    movement.x, movement.y, movement.z, (float)movement.length(), 0.0F);
        }
    }

    protected void shootEntity(Object entity, Vec3 direction, float velocity, float inaccuracy)
    {
        if(!invokeAny(entity, new String[] { "shoot", "shootFromRotation" },
                new Class<?>[] { double.class, double.class, double.class, float.class, float.class },
                direction.x, direction.y, direction.z, velocity, inaccuracy))
        {
            setEntityDeltaMovement(entity, direction.normalize().scale(velocity));
        }
    }

    protected void setEntityOwner(Object entity, Object owner)
    {
        if(owner != null)
        {
            invokeAny(entity, new String[] { "setOwner" }, new Class<?>[] { owner.getClass() }, owner);
            invokeAny(entity, new String[] { "setOwner" }, new Class<?>[] { Entity.class }, owner);
            invokeAny(entity, new String[] { "setOwner" }, new Class<?>[] { LivingEntity.class }, owner);
        }
    }

    protected boolean addFreshEntity(ServerLevel level, Object entity)
    {
        return entity instanceof Entity mcEntity && level.addFreshEntity(mcEntity);
    }

    protected boolean invokeAny(Object owner, String[] methodNames, Class<?>[] parameterTypes, Object... args)
    {
        if(owner == null)
        {
            return false;
        }
        for(String methodName : methodNames)
        {
            try
            {
                Method method = findMethod(owner.getClass(), methodName, parameterTypes);
                method.invoke(owner, args);
                return true;
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
        return false;
    }

    protected void teleportPlayer(ServerPlayer player, ServerLevel level, Vec3 pos)
    {
        player.teleportTo(level, pos.x, pos.y, pos.z, Set.<Relative>of(), player.getYRot(), player.getXRot(), false);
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

