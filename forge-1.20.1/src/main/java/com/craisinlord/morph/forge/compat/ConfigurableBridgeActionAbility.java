package com.craisinlord.morph.forge.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
    public String projectile;
    public String element;
    public Integer count;
    public Integer shots;
    public Double velocity;
    public Double speed;
    public Double spread;
    public Boolean twinShot;
    public Integer duration;
    public Integer durationTicks;
    public Double damageRadius;
    public Double distance;
    public Boolean huge;
    public Double minSpeed;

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
        if(count == null) count = 1;
        if(shots == null) shots = 1;
        if(velocity == null) velocity = 1.35D;
        if(speed == null) speed = velocity;
        if(spread == null) spread = 0.0D;
        if(twinShot == null) twinShot = false;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        invokeNativeState();
        applySelfMotion(player);
        spawnConfiguredProjectiles(serverLevel, player);
        applyAction(serverLevel, player);
        summonEntities(serverLevel, player);
        if(Boolean.TRUE.equals(explode) && explosionRadius > 0.0D)
        {
            serverLevel.explode(player, player.getX(), player.getY(), player.getZ(), explosionRadius.floatValue(), ServerLevel.ExplosionInteraction.MOB);
        }
        return true;
    }

    private void invokeNativeState()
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
    }

    private void triggerNativeAnimation()
    {
        if(triggerControllerName == null || triggerAnimName == null)
        {
            return;
        }
        try
        {
            Method method = findMethod(livingInstance.getClass(), "triggerAnim", String.class, String.class);
            method.invoke(livingInstance, triggerControllerName, triggerAnimName);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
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

    private void spawnConfiguredProjectiles(ServerLevel level, ServerPlayer player)
    {
        String entityId = resolveProjectileEntityId();
        if(entityId == null)
        {
            return;
        }
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(entityId)).orElse(null);
        if(entityType == null)
        {
            return;
        }

        int projectileCount = Math.max(1, count == null ? 1 : count);
        if(shots != null)
        {
            projectileCount = Math.max(projectileCount, shots);
        }
        if(Boolean.TRUE.equals(twinShot))
        {
            projectileCount = Math.max(projectileCount, 2);
        }

        for(int i = 0; i < projectileCount; i++)
        {
            Entity entity = entityType.create(level);
            if(entity == null)
            {
                continue;
            }
            Vec3 look = player.getViewVector(1.0F).normalize();
            Vec3 origin = player.getEyePosition().add(look.scale(1.0D));
            double yawOffset = projectileCount == 1 ? 0.0D : (i - (projectileCount - 1) / 2.0D) * (spread == null || spread == 0.0D ? 6.0D : spread);
            Vec3 direction = rotateY(look, Math.toRadians(yawOffset)).normalize();

            entity.setPos(origin.x, origin.y, origin.z);
            invokeNativeMethod(entity, "setOwner", new Class<?>[] { net.minecraft.world.entity.Entity.class }, player);
            invokeNativeMethod(entity, "setOwner", new Class<?>[] { LivingEntity.class }, player);
            if(invokeNativeMethod(entity, "shoot", new Class<?>[] { double.class, double.class, double.class, float.class, float.class }, direction.x, direction.y, direction.z, getProjectileSpeed().floatValue(), 0.0F) == null)
            {
                invokeNativeMethod(entity, "shootFromRotation", new Class<?>[] { net.minecraft.world.entity.Entity.class, float.class, float.class, float.class, float.class, float.class }, player, player.getXRot(), player.getYRot() + (float)yawOffset, 0.0F, getProjectileSpeed().floatValue(), 1.0F);
            }
            if(entity.getDeltaMovement().lengthSqr() < 1.0E-4D)
            {
                entity.setDeltaMovement(direction.scale(getProjectileSpeed()));
            }
            entity.setYRot(player.getYRot() + (float)yawOffset);
            entity.setXRot(player.getXRot());
            level.addFreshEntity(entity);
        }
        playDefaultProjectileSound(player);
    }

    private Double getProjectileSpeed()
    {
        return speed != null ? speed : velocity;
    }

    private Vec3 rotateY(Vec3 vec, double radians)
    {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(vec.x * cos - vec.z * sin, vec.y, vec.x * sin + vec.z * cos);
    }

    private String resolveProjectileEntityId()
    {
        if(projectile != null)
        {
            String key = projectile.toLowerCase();
            if(key.contains(":"))
            {
                return key;
            }
            if(type != null && type.startsWith("abilityAlexsCaves"))
            {
                return "alexscaves:" + key;
            }
            if(type != null && type.startsWith("abilityAlexsMobs"))
            {
                return "alexsmobs:" + key;
            }
            if(type != null && type.startsWith("abilityAntarchy"))
            {
                return switch (key)
                {
                    case "spit_bug", "spit_bug_spit" -> "antarchy:spit_bug_projectile";
                    case "lucid", "lucid_bolt" -> "antarchy:lucid_bolt";
                    case "brutalfly", "brutalfly_orb" -> "antarchy:brutalfly_orb";
                    case "water_bomb" -> "antarchy:water_bomb";
                    default -> "antarchy:" + key;
                };
            }
        }

        if(element != null && type != null && type.startsWith("abilityIceAndFire"))
        {
            return switch (element.toLowerCase())
            {
                case "ice" -> "iceandfire:ice_dragon_charge";
                case "lightning" -> "iceandfire:lightning_dragon_charge";
                case "hydra" -> "iceandfire:hydra_breath";
                case "sea_serpent" -> "iceandfire:sea_serpent_bubbles";
                case "pixie" -> "iceandfire:pixie_charge";
                default -> "iceandfire:fire_dragon_charge";
            };
        }

        if("abilityIceAndFireStymphalianFeathers".equals(type))
        {
            return "iceandfire:stymphalian_feather";
        }
        if("abilityAntarchySpitBugSpit".equals(type))
        {
            return "antarchy:spit_bug_projectile";
        }
        if("abilityAntarchyLucidBoltBurst".equals(type))
        {
            return "antarchy:lucid_bolt";
        }
        if("abilityAntarchyBrutalflySpit".equals(type))
        {
            return "antarchy:brutalfly_orb";
        }
        if("abilityAntarchyToreterrorWaterCannon".equals(type))
        {
            return "antarchy:water_bomb";
        }
        return null;
    }

    private void playDefaultProjectileSound(ServerPlayer player)
    {
        if(soundEventId != null)
        {
            return;
        }
        String soundId = resolveDefaultProjectileSoundId();
        SoundEvent sound = soundId == null ? null : resolveSound(soundId);
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, soundVolume.floatValue(), soundPitch.floatValue());
        }
    }

    private String resolveDefaultProjectileSoundId()
    {
        if(type == null)
        {
            return null;
        }
        if(type.startsWith("abilityIceAndFire"))
        {
            if("ice".equals(element)) return "iceandfire:icedragon_breath";
            if("lightning".equals(element)) return "iceandfire:lightningdragon_breath";
            if("hydra".equals(element)) return "iceandfire:hydra_spit";
            if("sea_serpent".equals(element)) return "iceandfire:sea_serpent_breath";
            if("pixie".equals(element)) return "iceandfire:pixie_wand";
            if("abilityIceAndFireStymphalianFeathers".equals(type)) return "iceandfire:stymphalian_bird_attack";
            return "iceandfire:firedragon_breath";
        }
        if(type.startsWith("abilityAlexsCaves"))
        {
            if("tephra".equals(projectile)) return "alexscaves:tephra_whistle";
            if("gumball".equals(projectile)) return "alexscaves:gumball_launch";
            return "alexscaves:sea_staff_cast";
        }
        if(type.startsWith("abilityAlexsMobs"))
        {
            if("fart".equals(projectile)) return "alexsmobs:sculk_boomer_fart";
            if("ice_shard".equals(projectile)) return "alexsmobs:froststalker_hurt";
            if("sand_shot".equals(projectile)) return "alexsmobs:guster_hurt";
            if("void_worm_shot".equals(projectile)) return "alexsmobs:void_worm_idle";
            return "alexsmobs:mosquito_loop";
        }
        if(type.startsWith("abilityAntarchy"))
        {
            if("abilityAntarchyToreterrorWaterCannon".equals(type)) return "antarchy:water_cannon_fire";
            if("abilityAntarchyNightmareBite".equals(type)) return "antarchy:nightmare_bite";
            return null;
        }
        return null;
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
            target.hurt(level.damageSources().mobAttack(player), damage.floatValue());
        }
        if(effectId != null)
        {
            net.minecraft.world.effect.MobEffect effect = BuiltInRegistries.MOB_EFFECT.getOptional(new ResourceLocation(effectId)).orElse(null);
            if(effect != null)
            {
                target.addEffect(new MobEffectInstance(effect, effectDuration, effectAmplifier));
            }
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
        Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(summonEntityId));
        if(type.isEmpty())
        {
            return;
        }
        for(int i = 0; i < summonCount; i++)
        {
            Entity entity = type.get().create(level);
            if(entity == null)
            {
                continue;
            }
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 1.0D + player.getRandom().nextDouble() * summonRadius;
            entity.moveTo(player.getX() + Math.cos(angle) * distance, player.getY(), player.getZ() + Math.sin(angle) * distance, player.getYRot(), 0.0F);
            if(entity instanceof Mob mob)
            {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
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
        ability.projectile = this.projectile;
        ability.element = this.element;
        ability.count = this.count;
        ability.shots = this.shots;
        ability.velocity = this.velocity;
        ability.speed = this.speed;
        ability.spread = this.spread;
        ability.twinShot = this.twinShot;
        ability.duration = this.duration;
        ability.durationTicks = this.durationTicks;
        ability.damageRadius = this.damageRadius;
        ability.distance = this.distance;
        ability.huge = this.huge;
        ability.minSpeed = this.minSpeed;
        return ability;
    }
}


