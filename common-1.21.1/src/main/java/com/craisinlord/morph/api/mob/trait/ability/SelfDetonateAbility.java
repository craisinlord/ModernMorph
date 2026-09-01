package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SelfDetonateAbility extends Ability<SelfDetonateAbility>
{
    public Double radius;
    public Double damage;
    public Double knockback;
    public Integer cooldown;
    public String soundEventId;

    public SelfDetonateAbility()
    {
        type = "abilitySelfDetonate";
    }

    @Override
    public void addHooks()
    {
        if(radius == null) radius = 4.0;
        if(damage == null) damage = 8.0;
        if(knockback == null) knockback = 1.4;
        if(cooldown == null) cooldown = 100;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.TNT))
        {
            return;
        }

        AABB box = player.getBoundingBox().inflate(radius);
        for(LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e)))
        {
            double distance = player.distanceTo(target);
            if(distance > radius)
            {
                continue;
            }
            double falloff = 1.0 - (distance / radius);
            target.hurt(player.damageSources().playerAttack((ServerPlayer)player), (float)(damage * falloff));

            Vec3 knockDir = target.position().subtract(player.position()).normalize();
            target.setDeltaMovement(target.getDeltaMovement().add(knockDir.x * knockback * falloff, 0.4 * falloff, knockDir.z * knockback * falloff));
            target.hurtMarked = true;
        }

        if(player.level() instanceof ServerLevel serverLevel)
        {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.5, player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.GENERIC_EXPLODE.value();
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.5F, 1.0F);

        player.getCooldowns().addCooldown(Items.TNT, cooldown);
    }

    @Override
    public SelfDetonateAbility copy()
    {
        SelfDetonateAbility ability = new SelfDetonateAbility();
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.cooldown = this.cooldown;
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
