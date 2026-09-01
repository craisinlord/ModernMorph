package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class MeleeSweepAbility extends Ability<MeleeSweepAbility>
{
    public Double range;
    public Double damage;
    public Double arcDegrees;
    public Integer cooldown;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public MeleeSweepAbility()
    {
        type = "abilityMeleeSweep";
    }

    @Override
    public void addHooks()
    {
        if(range == null)
        {
            range = 3.5;
        }
        if(damage == null)
        {
            damage = 8.0;
        }
        if(arcDegrees == null)
        {
            arcDegrees = 140.0;
        }
        if(cooldown == null)
        {
            cooldown = 30;
        }
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.STICK))
        {
            return;
        }

        Vec3 look = player.getViewVector(1.0F).normalize();
        AABB searchBox = player.getBoundingBox().inflate(range);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));

        double halfArcCos = Math.cos(Math.toRadians(arcDegrees / 2.0));
        boolean hitAnything = false;

        for(LivingEntity target : candidates)
        {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
            if(toTarget.length() > range)
            {
                continue;
            }
            if(toTarget.lengthSqr() > 1.0E-4)
            {
                double facing = look.dot(toTarget.normalize());
                if(facing < halfArcCos)
                {
                    continue;
                }
            }

            target.hurt(player.damageSources().playerAttack((ServerPlayer)player), damage.floatValue());
            hitAnything = true;
        }

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        if(hitAnything)
        {
            net.minecraft.sounds.SoundEvent sound = soundEventId != null
                    ? net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.ResourceLocation.parse(soundEventId)).orElse(null)
                    : null;
            if(sound == null)
            {
                sound = SoundEvents.PLAYER_ATTACK_SWEEP;
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        player.getCooldowns().addCooldown(Items.STICK, cooldown);
    }

    @Override
    public MeleeSweepAbility copy()
    {
        MeleeSweepAbility ability = new MeleeSweepAbility();
        ability.range = this.range;
        ability.damage = this.damage;
        ability.arcDegrees = this.arcDegrees;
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
