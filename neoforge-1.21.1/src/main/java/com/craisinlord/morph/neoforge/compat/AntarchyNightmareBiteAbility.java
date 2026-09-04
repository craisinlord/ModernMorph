package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.content.AntarchyObjects;
import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.content.entity.nightmare.NightmareBiteEntity;
import com.craisinlord.antarchy.neoforge.registry.AntarchyNeoforgeEntites;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class AntarchyNightmareBiteAbility extends BridgeAbility<AntarchyNightmareBiteAbility>
{
    public Double range;
    public Double damage;
    public Integer dreadTicks;
    public Integer weaknessTicks;

    public AntarchyNightmareBiteAbility()
    {
        type = "abilityAntarchyNightmareBite";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 34;
        if(range == null) range = 5.0D;
        if(damage == null) damage = 7.0D;
        if(dreadTicks == null) dreadTicks = 160;
        if(weaknessTicks == null) weaknessTicks = 100;
        if(animControllerName == null) animControllerName = "special_controller";
        if(animName == null) animName = "attack";
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel level))
        {
            return false;
        }

        LivingEntity target = getLookTarget(player, range, 1.4D);
        if(target == null)
        {
            target = getNearestForwardTarget(level, player);
        }
        if(target == null)
        {
            return false;
        }

        applyDreadEffects(target);
        boolean nativeBiteHandlesHit = spawnNativeBite(level, target);
        if(!nativeBiteHandlesHit)
        {
            applyBiteHit(player, target);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY(0.65D), target.getZ(), 10, 0.24D, 0.22D, 0.24D, 0.01D);
        }
        return true;
    }

    private LivingEntity getNearestForwardTarget(ServerLevel level, ServerPlayer player)
    {
        Vec3 forward = player.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        if(forward.lengthSqr() < 1.0E-4D)
        {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        forward = forward.normalize();
        AABB area = player.getBoundingBox().inflate(range, 2.0D, range);
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for(LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive()))
        {
            Vec3 toCandidate = candidate.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
            double distanceSqr = toCandidate.lengthSqr();
            if(distanceSqr > range * range || distanceSqr < 1.0E-4D)
            {
                continue;
            }
            if(toCandidate.normalize().dot(forward) < 0.25D)
            {
                continue;
            }
            if(distanceSqr < bestScore)
            {
                best = candidate;
                bestScore = distanceSqr;
            }
        }
        return best;
    }

    private void applyDreadEffects(LivingEntity target)
    {
        target.addEffect(new MobEffectInstance(AntarchyObjects.DREAD.get(), dreadTicks, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weaknessTicks, 0));
    }

    private boolean spawnNativeBite(ServerLevel level, LivingEntity target)
    {
        try
        {
            if(target instanceof Player playerTarget)
            {
                NightmareBiteEntity.spawnAt(level, playerTarget, false);
                return true;
            }

            NightmareBiteEntity bite = new NightmareBiteEntity(AntarchyNeoforgeEntites.NIGHTMARE_BITE.get(), level);
            setField(bite, "targetId", target.getUUID());
            setField(bite, "approachSide", target.getRandom().nextBoolean() ? 1 : -1);
            invoke(bite, "setPhaseTwo", boolean.class, false);
            invoke(bite, "updateTrackingPosition", LivingEntity.class, double.class, target, 0.0D);
            level.addFreshEntity(bite);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
        return false;
    }

    private void applyBiteHit(ServerPlayer player, LivingEntity target)
    {
        if(target.distanceToSqr(player) > range * range)
        {
            return;
        }
        target.hurt(player.damageSources().magic(), damage.floatValue());
        Vec3 push = target.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        if(push.lengthSqr() < 1.0E-4D)
        {
            push = player.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        }
        if(push.lengthSqr() > 1.0E-4D)
        {
            Vec3 normalized = push.normalize();
            target.push(normalized.x * 0.85D, 0.25D, normalized.z * 0.85D);
            target.hurtMarked = true;
        }
        player.level().playSound(null, target.getX(), target.getY(), target.getZ(), AntarchySoundEvents.NIGHTMARE_BITE.get(), SoundSource.PLAYERS, 1.0F, 0.72F + player.getRandom().nextFloat() * 0.08F);
    }

    private void setField(Object owner, String fieldName, Object value) throws ReflectiveOperationException
    {
        Field field = findField(owner.getClass(), fieldName);
        field.set(owner, value);
    }

    private void invoke(Object owner, String methodName, Class<?> parameterType, Object arg) throws ReflectiveOperationException
    {
        Method method = findMethod(owner.getClass(), methodName, parameterType);
        method.invoke(owner, arg);
    }

    private void invoke(Object owner, String methodName, Class<?> firstType, Class<?> secondType, Object firstArg, Object secondArg) throws ReflectiveOperationException
    {
        Method method = findMethod(owner.getClass(), methodName, firstType, secondType);
        method.invoke(owner, firstArg, secondArg);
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
    public AntarchyNightmareBiteAbility copy()
    {
        AntarchyNightmareBiteAbility ability = new AntarchyNightmareBiteAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.damage = this.damage;
        ability.dreadTicks = this.dreadTicks;
        ability.weaknessTicks = this.weaknessTicks;
        return ability;
    }
}
