package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public class ShootRegisteredProjectileAbility extends Ability<ShootRegisteredProjectileAbility>
{
    public String projectileEntityId;
    public Double velocity;
    public Double inaccuracy;
    public String soundEventId;
    public Double soundVolume;
    public Double soundPitch;

    public ShootRegisteredProjectileAbility()
    {
        type = "abilityShootProjectile";
    }

    @Override
    public void addHooks()
    {
        if(velocity == null)
        {
            velocity = 1.5;
        }
        if(inaccuracy == null)
        {
            inaccuracy = 1.0;
        }
        if(cooldown == null)
        {
            cooldown = 20;
        }
        if(soundVolume == null)
        {
            soundVolume = 1.0;
        }
        if(soundPitch == null)
        {
            soundPitch = 1.0;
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
        if(!isDown || !(player instanceof ServerPlayer) || projectileEntityId == null)
        {
            return;
        }

        if(isOnCooldown())
        {
            sendCooldownMessage();
            return;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(projectileEntityId)).orElse(null);
        if(entityType == null)
        {
            return;
        }

        Entity spawned = entityType.create(player.level(), EntitySpawnReason.MOB_SUMMONED);
        if(!(spawned instanceof Projectile projectile))
        {
            return;
        }

        Vec3 look = player.getViewVector(1.0F);
        double x = player.getX() + look.x * 1.2;
        double y = player.getEyeY() - 0.1;
        double z = player.getZ() + look.z * 1.2;

        projectile.setOwner(player);
        projectile.setPos(x, y, z);
        projectile.shoot(look.x, look.y, look.z, velocity.floatValue(), inaccuracy.floatValue());

        player.level().addFreshEntity(spawned);

        net.minecraft.sounds.SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.BLAZE_SHOOT;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, soundVolume.floatValue(), soundPitch.floatValue());

        startCooldown();
    }

    @Override
    public ShootRegisteredProjectileAbility copy()
    {
        ShootRegisteredProjectileAbility ability = new ShootRegisteredProjectileAbility();
        ability.projectileEntityId = this.projectileEntityId;
        ability.velocity = this.velocity;
        ability.inaccuracy = this.inaccuracy;
        ability.cooldown = this.cooldown;
        ability.soundEventId = this.soundEventId;
        ability.soundVolume = this.soundVolume;
        ability.soundPitch = this.soundPitch;
        ability.slot = this.slot;
        return ability;
    }

    @Override
    public boolean isActive()
    {
        return true;
    }
}
