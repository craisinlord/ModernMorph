package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

public class RideAbility extends Ability<RideAbility>
{
    public Double range;
    public Double damagePerTick;
    public Integer damageIntervalTicks;
    public Integer maxDurationTicks;
    public String soundEventId;

    private transient LivingEntity rideTarget;
    private transient int ticksSinceLastDamage;
    private transient int ticksRidden;

    public RideAbility()
    {
        type = "abilityRide";
    }

    @Override
    public void addHooks()
    {
        if(range == null) range = 6.0;
        if(damagePerTick == null) damagePerTick = 2.0;
        if(damageIntervalTicks == null) damageIntervalTicks = 15;
        if(maxDurationTicks == null) maxDurationTicks = 100;
        if(cooldown == null) cooldown = 60;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(rideTarget == null || !(player instanceof ServerPlayer serverPlayer))
        {
            return;
        }

        if(!rideTarget.isAlive() || player.getVehicle() != rideTarget)
        {
            rideTarget = null;
            return;
        }

        ticksSinceLastDamage++;
        ticksRidden++;
        if(ticksSinceLastDamage >= damageIntervalTicks)
        {
            ticksSinceLastDamage = 0;
            rideTarget.hurt(player.damageSources().playerAttack(serverPlayer), damagePerTick.floatValue());
        }

        if(ticksRidden >= maxDurationTicks)
        {
            player.stopRiding();
            rideTarget = null;
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer))
        {
            return;
        }

        if(rideTarget != null)
        {
            player.stopRiding();
            rideTarget = null;
            return;
        }

        if(isOnCooldown())
        {
            sendCooldownMessage();
            return;
        }

        AABB box = player.getBoundingBox().inflate(range);
        LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e))
                .stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);

        if(target == null || !player.startRiding(target, true))
        {
            return;
        }

        rideTarget = target;
        ticksSinceLastDamage = 0;
        ticksRidden = 0;

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.SLIME_SQUISH;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        startCooldown();
    }

    @Override
    public RideAbility copy()
    {
        RideAbility ability = new RideAbility();
        ability.range = this.range;
        ability.damagePerTick = this.damagePerTick;
        ability.damageIntervalTicks = this.damageIntervalTicks;
        ability.maxDurationTicks = this.maxDurationTicks;
        ability.soundEventId = this.soundEventId;
        ability.cooldown = this.cooldown;
        ability.slot = this.slot;
        return ability;
    }

    @Override
    public boolean isActive()
    {
        return true;
    }
}
