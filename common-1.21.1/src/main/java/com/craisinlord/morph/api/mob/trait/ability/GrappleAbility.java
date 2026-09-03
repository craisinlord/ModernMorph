package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Comparator;

public class GrappleAbility extends Ability<GrappleAbility>
{
    public Double range;
    public Double damage;
    public Integer pullDurationTicks;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    private transient LivingEntity grabTarget;
    private transient int grabTicksRemaining;

    public GrappleAbility()
    {
        type = "abilityGrapple";
    }

    @Override
    public void addHooks()
    {
        if(range == null)
        {
            range = 8.0;
        }
        if(damage == null)
        {
            damage = 6.0;
        }
        if(pullDurationTicks == null)
        {
            pullDurationTicks = 15;
        }
        if(cooldown == null)
        {
            cooldown = 60;
        }
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(grabTarget == null)
        {
            return;
        }

        if(!grabTarget.isAlive() || grabTarget.distanceTo(player) > range * 1.5)
        {
            grabTarget = null;
            return;
        }

        Vec3 pullTo = player.position().add(0, player.getBbHeight() * 0.5, 0);
        Vec3 offset = pullTo.subtract(grabTarget.getBoundingBox().getCenter());
        double distance = offset.length();
        if(distance > 1.0E-4)
        {
            Vec3 pull = offset.normalize().scale(Math.min(1.0, 0.2 + distance * 0.18));
            grabTarget.setDeltaMovement(grabTarget.getDeltaMovement().scale(0.35).add(pull));
            grabTarget.hurtMarked = true;
            grabTarget.fallDistance = 0.0F;
        }

        grabTicksRemaining--;
        if(grabTicksRemaining <= 0)
        {
            if(player instanceof ServerPlayer serverPlayer)
            {
                grabTarget.hurt(player.damageSources().mobAttack(player), damage.floatValue());
            }
            grabTarget = null;
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || grabTarget != null)
        {
            return;
        }

        if(isOnCooldown())
        {
            sendCooldownMessage();
            return;
        }

        AABB searchBox = player.getBoundingBox().inflate(range);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));

        LivingEntity target = candidates.stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);

        if(target == null)
        {
            return;
        }

        grabTarget = target;
        grabTicksRemaining = pullDurationTicks;

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        net.minecraft.sounds.SoundEvent sound = soundEventId != null
                ? net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.FISHING_BOBBER_RETRIEVE;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        startCooldown();
    }

    @Override
    public GrappleAbility copy()
    {
        GrappleAbility ability = new GrappleAbility();
        ability.range = this.range;
        ability.damage = this.damage;
        ability.pullDurationTicks = this.pullDurationTicks;
        ability.cooldown = this.cooldown;
        ability.animControllerName = this.animControllerName;
        ability.animName = this.animName;
        ability.soundEventId = this.soundEventId;
        ability.slot = this.slot;
        return ability;
    }

    @Override
    public boolean isActive()
    {
        return true;
    }
}
