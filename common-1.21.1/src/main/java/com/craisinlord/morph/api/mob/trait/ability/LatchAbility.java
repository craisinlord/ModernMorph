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
import java.util.List;

public class LatchAbility extends Ability<LatchAbility>
{
    public Double range;
    public Double damagePerTick;
    public Integer damageIntervalTicks;
    public Integer maxDurationTicks;
    public String soundEventId;

    private transient LivingEntity latchedTarget;
    private transient int ticksSinceLastDamage;
    private transient int ticksLatched;

    public LatchAbility()
    {
        type = "abilityLatch";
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
        if(latchedTarget == null || !(player instanceof ServerPlayer))
        {
            return;
        }

        if(!latchedTarget.isAlive() || player.distanceTo(latchedTarget) > range * 2)
        {
            latchedTarget = null;
            return;
        }

        player.setPos(latchedTarget.getX(), latchedTarget.getY() + latchedTarget.getBbHeight(), latchedTarget.getZ());

        ticksSinceLastDamage++;
        ticksLatched++;
        if(ticksSinceLastDamage >= damageIntervalTicks)
        {
            ticksSinceLastDamage = 0;
            latchedTarget.hurt(player.damageSources().playerAttack((ServerPlayer)player), damagePerTick.floatValue());
        }

        if(ticksLatched >= maxDurationTicks)
        {
            latchedTarget = null;
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || latchedTarget != null)
        {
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

        if(target == null)
        {
            return;
        }

        latchedTarget = target;
        ticksSinceLastDamage = 0;
        ticksLatched = 0;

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
    public LatchAbility copy()
    {
        LatchAbility ability = new LatchAbility();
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
