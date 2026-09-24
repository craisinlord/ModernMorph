package com.craisinlord.morph.neoforge.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;

public class CataclysmBridgeActionAbility extends BridgeAbility<CataclysmBridgeActionAbility>
{
    public String nativeClassName;
    public String animationFieldName;
    public String animationStateName;
    public Integer attackState;
    public Double radius;
    public Double range;
    public Double damage;
    public Double knockback;
    public Boolean lineAttack;
    public Boolean selfMotion;
    public Double selfMotionForward;
    public Double selfMotionUp;
    public String effectId;
    public Integer effectDuration;
    public Integer effectAmplifier;
    public Integer fireTicks;

    public CataclysmBridgeActionAbility()
    {
        type = "abilityCataclysmAction";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 70;
        if(radius == null) radius = 3.0D;
        if(range == null) range = 8.0D;
        if(damage == null) damage = 6.0D;
        if(knockback == null) knockback = 0.5D;
        if(lineAttack == null) lineAttack = false;
        if(selfMotion == null) selfMotion = false;
        if(selfMotionForward == null) selfMotionForward = 0.0D;
        if(selfMotionUp == null) selfMotionUp = 0.0D;
        if(effectDuration == null) effectDuration = 100;
        if(effectAmplifier == null) effectAmplifier = 0;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }
        invokeNativeAnimation(player);
        applySelfMotion(player);
        applyTargets(serverLevel, player);
        return true;
    }

    private void invokeNativeAnimation(ServerPlayer player)
    {
        if(livingInstance == null || nativeClassName == null || !livingInstance.getClass().getName().equals(nativeClassName))
        {
            return;
        }
        setNativeAnimation(livingInstance, animationFieldName);
        if(attackState != null)
        {
            invokeNativeMethod(livingInstance, "setAttackState", new Class<?>[] { int.class }, attackState);
        }
        if(animationStateName != null)
        {
            Object state = invokeNativeMethod(livingInstance, "getAnimationState", new Class<?>[] { String.class }, animationStateName);
            startAnimationState(state, player.tickCount);
        }

        java.util.List<com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op> syncOps = new java.util.ArrayList<>();
        if(animationFieldName != null)
        {
            syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimField(animationFieldName));
        }
        if(attackState != null)
        {
            syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodInt("setAttackState", attackState));
        }
        if(animationStateName != null)
        {
            syncOps.add(com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimationStateStart(animationStateName, player.tickCount));
        }
        if(!syncOps.isEmpty())
        {
            syncNativeState(player, syncOps.toArray(new com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op[0]));
        }
    }

    private void startAnimationState(Object state, int tick)
    {
        if(state == null)
        {
            return;
        }
        try
        {
            Method method = state.getClass().getMethod("start", int.class);
            method.invoke(state, tick);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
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

    private void applyTargets(ServerLevel level, ServerPlayer player)
    {
        AABB box = Boolean.TRUE.equals(lineAttack)
                ? player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(range)).inflate(radius)
                : player.getBoundingBox().inflate(radius);
        for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive() && entity != player))
        {
            if(Boolean.TRUE.equals(lineAttack) && !isInFront(player, target))
            {
                continue;
            }
            if(damage > 0.0D)
            {
                target.hurt(level.damageSources().source(DamageTypes.MOB_ATTACK, player), damage.floatValue());
            }
            if(effectId != null)
            {
                BuiltInRegistries.MOB_EFFECT.getOptional(Identifier.parse(effectId))
                        .ifPresent(effect -> target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), effectDuration, effectAmplifier)));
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
        }
    }

    private boolean isInFront(ServerPlayer player, Entity target)
    {
        Vec3 toTarget = target.position().subtract(player.position()).normalize();
        return player.getViewVector(1.0F).normalize().dot(toTarget) > 0.35D;
    }

    @Override
    public CataclysmBridgeActionAbility copy()
    {
        CataclysmBridgeActionAbility ability = new CataclysmBridgeActionAbility();
        copyBridgeFieldsTo(ability);
        ability.type = this.type;
        ability.nativeClassName = this.nativeClassName;
        ability.animationFieldName = this.animationFieldName;
        ability.animationStateName = this.animationStateName;
        ability.attackState = this.attackState;
        ability.radius = this.radius;
        ability.range = this.range;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.lineAttack = this.lineAttack;
        ability.selfMotion = this.selfMotion;
        ability.selfMotionForward = this.selfMotionForward;
        ability.selfMotionUp = this.selfMotionUp;
        ability.effectId = this.effectId;
        ability.effectDuration = this.effectDuration;
        ability.effectAmplifier = this.effectAmplifier;
        ability.fireTicks = this.fireTicks;
        return ability;
    }
}
