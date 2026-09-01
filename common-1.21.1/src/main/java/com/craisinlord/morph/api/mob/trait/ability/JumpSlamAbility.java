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

public class JumpSlamAbility extends Ability<JumpSlamAbility>
{
    public Double jumpVelocityUp;
    public Double jumpVelocityForward;
    public Double slamRadius;
    public Double slamDamage;
    public Double slamKnockback;
    public Integer cooldown;
    public String animControllerName;
    public String jumpAnimName;
    public String landAnimName;
    public String jumpSoundEventId;
    public String landSoundEventId;

    private transient boolean airborne;
    private transient boolean hasLeftGround;

    public JumpSlamAbility()
    {
        type = "abilityJumpSlam";
    }

    @Override
    public void addHooks()
    {
        if(jumpVelocityUp == null) jumpVelocityUp = 1.15;
        if(jumpVelocityForward == null) jumpVelocityForward = 0.6;
        if(slamRadius == null) slamRadius = 6.0;
        if(slamDamage == null) slamDamage = 8.0;
        if(slamKnockback == null) slamKnockback = 1.2;
        if(cooldown == null) cooldown = 100;
        if(animControllerName == null) animControllerName = "controller";
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(!airborne || !(player instanceof ServerPlayer))
        {
            return;
        }

        if(!hasLeftGround)
        {
            if(!player.onGround())
            {
                hasLeftGround = true;
            }
            return;
        }

        if(player.onGround())
        {
            performSlam();
            airborne = false;
            hasLeftGround = false;
            player.getCooldowns().addCooldown(Items.ELYTRA, cooldown);
        }
    }

    private void performSlam()
    {
        AABB box = player.getBoundingBox().inflate(slamRadius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));

        for(LivingEntity target : targets)
        {
            double distance = player.distanceTo(target);
            if(distance > slamRadius)
            {
                continue;
            }
            target.hurt(player.damageSources().playerAttack((ServerPlayer)player), slamDamage.floatValue());

            Vec3 knockDir = target.position().subtract(player.position()).normalize();
            double falloff = 1.0 - (distance / slamRadius);
            target.setDeltaMovement(target.getDeltaMovement().add(
                    knockDir.x * slamKnockback * falloff,
                    0.4 * falloff,
                    knockDir.z * slamKnockback * falloff));
            target.hurtMarked = true;
        }

        if(landAnimName != null)
        {
            triggerAnimation(animControllerName, landAnimName);
        }

        net.minecraft.sounds.SoundEvent sound = landSoundEventId != null
                ? net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.ResourceLocation.parse(landSoundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.GENERIC_EXPLODE.value();
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || airborne || !(player instanceof ServerPlayer) || !player.onGround() || player.getCooldowns().isOnCooldown(Items.ELYTRA))
        {
            return;
        }

        Vec3 look = player.getViewVector(1.0F);
        player.setDeltaMovement(look.x * jumpVelocityForward, jumpVelocityUp, look.z * jumpVelocityForward);
        player.hurtMarked = true;
        airborne = true;
        hasLeftGround = false;

        if(jumpAnimName != null)
        {
            triggerAnimation(animControllerName, jumpAnimName);
        }

        net.minecraft.sounds.SoundEvent sound = jumpSoundEventId != null
                ? net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.ResourceLocation.parse(jumpSoundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.GENERIC_EXPLODE.value();
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public JumpSlamAbility copy()
    {
        JumpSlamAbility ability = new JumpSlamAbility();
        ability.jumpVelocityUp = this.jumpVelocityUp;
        ability.jumpVelocityForward = this.jumpVelocityForward;
        ability.slamRadius = this.slamRadius;
        ability.slamDamage = this.slamDamage;
        ability.slamKnockback = this.slamKnockback;
        ability.cooldown = this.cooldown;
        ability.animControllerName = this.animControllerName;
        ability.jumpAnimName = this.jumpAnimName;
        ability.landAnimName = this.landAnimName;
        ability.jumpSoundEventId = this.jumpSoundEventId;
        ability.landSoundEventId = this.landSoundEventId;
        ability.slot = this.slot;
        return ability;
    }

    @Override
    public boolean isActive()
    {
        return true;
    }
}
