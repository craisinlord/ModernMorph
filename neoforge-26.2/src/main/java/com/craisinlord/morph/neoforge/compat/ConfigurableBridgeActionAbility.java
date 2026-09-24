package com.craisinlord.morph.neoforge.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ConfigurableBridgeActionAbility extends BridgeAbility<ConfigurableBridgeActionAbility>
{
    public String nativeClassName;
    public String animationFieldName;
    public String triggerControllerName;
    public String triggerAnimName;
    public List<String> trueBooleanMethods;
    public List<String> falseBooleanMethods;
    public List<String> noArgMethods;
    public Map<String, Integer> intMethods;
    public Double radius;
    public Double range;
    public Double damage;
    public Double knockback;
    public Double pullStrength;
    public Integer fireTicks;
    public String effectId;
    public Integer effectDuration;
    public Integer effectAmplifier;
    public String summonEntityId;
    public Integer summonCount;
    public Double summonRadius;
    public Boolean lineAttack;
    public Boolean selfMotion;
    public Double selfMotionUp;
    public Double selfMotionForward;
    public Boolean explode;
    public Double explosionRadius;

    public ConfigurableBridgeActionAbility()
    {
        type = "abilityConfigurableBridgeAction";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 80;
        if(radius == null) radius = 3.0D;
        if(range == null) range = 12.0D;
        if(damage == null) damage = 0.0D;
        if(knockback == null) knockback = 0.0D;
        if(pullStrength == null) pullStrength = 0.0D;
        if(effectDuration == null) effectDuration = 100;
        if(effectAmplifier == null) effectAmplifier = 0;
        if(summonCount == null) summonCount = 0;
        if(summonRadius == null) summonRadius = 3.0D;
        if(lineAttack == null) lineAttack = false;
        if(selfMotion == null) selfMotion = false;
        if(selfMotionUp == null) selfMotionUp = 0.0D;
        if(selfMotionForward == null) selfMotionForward = 0.0D;
        if(explode == null) explode = false;
        if(explosionRadius == null) explosionRadius = 0.0D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        invokeNativeState(player);
        applySelfMotion(player);
        applyAction(serverLevel, player);
        summonEntities(serverLevel, player);
        if(Boolean.TRUE.equals(explode) && explosionRadius > 0.0D)
        {
            serverLevel.explode(player, player.getX(), player.getY(), player.getZ(), explosionRadius.floatValue(), ServerLevel.ExplosionInteraction.MOB);
        }
        return true;
    }

    private void invokeNativeState(ServerPlayer player)
    {
        if(livingInstance == null || nativeClassName == null || !livingInstance.getClass().getName().equals(nativeClassName))
        {
            return;
        }
        setNativeAnimation();
        triggerNativeAnimation();
        invokeBooleanMethods(trueBooleanMethods, true);
        invokeBooleanMethods(falseBooleanMethods, false);
        invokeNoArgMethods();
        invokeIntMethods();
        syncNativeStateToClients(player);
    }

    private void triggerNativeAnimation()
    {
        if(triggerControllerName == null || triggerAnimName == null)
        {
            return;
        }
        triggerAnimation(triggerControllerName, triggerAnimName);
    }

    private void syncNativeStateToClients(ServerPlayer player)
    {
        java.util.List<com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op> syncOps = new java.util.ArrayList<>();
        if(animationFieldName != null)
        {
            syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimField(animationFieldName));
        }
        if(trueBooleanMethods != null)
        {
            for(String methodName : trueBooleanMethods)
            {
                syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean(methodName, true));
            }
        }
        if(falseBooleanMethods != null)
        {
            for(String methodName : falseBooleanMethods)
            {
                syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean(methodName, false));
            }
        }
        if(noArgMethods != null)
        {
            for(String methodName : noArgMethods)
            {
                syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodNoArg(methodName));
            }
        }
        if(intMethods != null)
        {
            for(Map.Entry<String, Integer> entry : intMethods.entrySet())
            {
                syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodInt(entry.getKey(), entry.getValue()));
            }
        }
        if(!syncOps.isEmpty())
        {
            syncNativeState(player, syncOps.toArray(new com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op[0]));
        }
    }

    private void setNativeAnimation()
    {
        if(animationFieldName == null)
        {
            return;
        }
        try
        {
            Field field = findField(livingInstance.getClass(), animationFieldName);
            Object animation = field.get(null);
            for(Method method : livingInstance.getClass().getMethods())
            {
                if(method.getName().equals("setAnimation") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(animation))
                {
                    method.invoke(livingInstance, animation);
                    return;
                }
            }
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private void invokeBooleanMethods(List<String> methods, boolean value)
    {
        if(methods == null)
        {
            return;
        }
        for(String methodName : methods)
        {
            try
            {
                Method method = findMethod(livingInstance.getClass(), methodName, boolean.class);
                method.invoke(livingInstance, value);
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
    }

    private void invokeNoArgMethods()
    {
        if(noArgMethods == null)
        {
            return;
        }
        for(String methodName : noArgMethods)
        {
            try
            {
                Method method = findMethod(livingInstance.getClass(), methodName);
                method.invoke(livingInstance);
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
    }

    private void invokeIntMethods()
    {
        if(intMethods == null)
        {
            return;
        }
        for(Map.Entry<String, Integer> entry : intMethods.entrySet())
        {
            try
            {
                Method method = findMethod(livingInstance.getClass(), entry.getKey(), int.class);
                method.invoke(livingInstance, entry.getValue());
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
    }

    private void applySelfMotion(ServerPlayer player)
    {
        if(!Boolean.TRUE.equals(selfMotion))
        {
            return;
        }
        Vec3 motion = player.getViewVector(1.0F).scale(selfMotionForward).add(0.0D, selfMotionUp, 0.0D);
        player.setDeltaMovement(player.getDeltaMovement().add(motion));
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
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

    private void applyAction(ServerLevel level, ServerPlayer player)
    {
        AABB box;
        if(Boolean.TRUE.equals(lineAttack))
        {
            Vec3 look = player.getViewVector(1.0F);
            box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(radius);
        }
        else
        {
            box = player.getBoundingBox().inflate(radius, radius, radius);
        }
        for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive() && entity != player))
        {
            if(Boolean.TRUE.equals(lineAttack) && !isInFront(player, target))
            {
                continue;
            }
            applyTargetEffects(level, player, target);
        }
    }

    private boolean isInFront(ServerPlayer player, LivingEntity target)
    {
        Vec3 toTarget = target.position().subtract(player.position()).normalize();
        return player.getViewVector(1.0F).normalize().dot(toTarget) > 0.35D;
    }

    private void applyTargetEffects(ServerLevel level, ServerPlayer player, LivingEntity target)
    {
        if(damage > 0.0D)
        {
            target.hurt(level.damageSources().source(DamageTypes.MOB_ATTACK, player), damage.floatValue());
        }
        if(effectId != null)
        {
            BuiltInRegistries.MOB_EFFECT.getOptional(Identifier.parse(effectId))
                    .ifPresent(mobEffect -> target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect), effectDuration, effectAmplifier)));
        }
        if(fireTicks != null && fireTicks > 0)
        {
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), fireTicks * 20));
        }
        Vec3 away = target.position().subtract(player.position()).normalize();
        if(knockback > 0.0D)
        {
            target.push(away.x * knockback, 0.25D, away.z * knockback);
            target.hurtMarked = true;
        }
        if(pullStrength > 0.0D)
        {
            Vec3 pull = player.position().subtract(target.position()).normalize().scale(pullStrength);
            target.push(pull.x, 0.15D, pull.z);
            target.hurtMarked = true;
        }
    }

    private void summonEntities(ServerLevel level, ServerPlayer player)
    {
        if(summonEntityId == null || summonCount <= 0)
        {
            return;
        }
        Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(summonEntityId));
        if(type.isEmpty())
        {
            return;
        }
        for(int i = 0; i < summonCount; i++)
        {
            Entity entity = type.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if(entity == null)
            {
                continue;
            }
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 1.0D + player.getRandom().nextDouble() * summonRadius;
            moveEntity(entity, player.getX() + Math.cos(angle) * distance, player.getY(), player.getZ() + Math.sin(angle) * distance, player.getYRot(), 0.0F);
            if(entity instanceof Mob mob)
            {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                LivingEntity target = getLookTarget(player, range, radius);
                if(target != null)
                {
                    mob.setTarget(target);
                }
            }
            level.addFreshEntity(entity);
        }
    }

    @Override
    protected void playConfiguredSound(ServerPlayer player)
    {
        if(soundEventId != null)
        {
            super.playConfiguredSound(player);
        }
    }

    @Override
    public ConfigurableBridgeActionAbility copy()
    {
        ConfigurableBridgeActionAbility ability = new ConfigurableBridgeActionAbility();
        copyBridgeFieldsTo(ability);
        ability.type = this.type;
        ability.nativeClassName = this.nativeClassName;
        ability.animationFieldName = this.animationFieldName;
        ability.triggerControllerName = this.triggerControllerName;
        ability.triggerAnimName = this.triggerAnimName;
        ability.trueBooleanMethods = this.trueBooleanMethods;
        ability.falseBooleanMethods = this.falseBooleanMethods;
        ability.noArgMethods = this.noArgMethods;
        ability.intMethods = this.intMethods;
        ability.radius = this.radius;
        ability.range = this.range;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.pullStrength = this.pullStrength;
        ability.fireTicks = this.fireTicks;
        ability.effectId = this.effectId;
        ability.effectDuration = this.effectDuration;
        ability.effectAmplifier = this.effectAmplifier;
        ability.summonEntityId = this.summonEntityId;
        ability.summonCount = this.summonCount;
        ability.summonRadius = this.summonRadius;
        ability.lineAttack = this.lineAttack;
        ability.selfMotion = this.selfMotion;
        ability.selfMotionUp = this.selfMotionUp;
        ability.selfMotionForward = this.selfMotionForward;
        ability.explode = this.explode;
        ability.explosionRadius = this.explosionRadius;
        return ability;
    }
}
