package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AreaDamageAbility extends Ability<AreaDamageAbility>
{
    public Double radius;
    public Double damage;
    public Double knockback;
    public Integer cooldown;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public AreaDamageAbility()
    {
        type = "abilityAreaDamage";
    }

    @Override
    public void addHooks()
    {
        if(radius == null) radius = 3.0;
        if(damage == null) damage = 6.0;
        if(knockback == null) knockback = 1.0;
        if(cooldown == null) cooldown = 40;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.IRON_SWORD))
        {
            return;
        }

        AABB box = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));

        for(LivingEntity target : targets)
        {
            double distance = player.distanceTo(target);
            if(distance > radius)
            {
                continue;
            }
            target.hurt(player.damageSources().playerAttack((ServerPlayer)player), damage.floatValue());

            if(knockback > 0)
            {
                Vec3 knockDir = target.position().subtract(player.position()).normalize();
                target.setDeltaMovement(target.getDeltaMovement().add(knockDir.x * knockback, 0.35, knockDir.z * knockback));
                target.hurtMarked = true;
            }
        }

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.PLAYER_ATTACK_STRONG;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.IRON_SWORD, cooldown);
    }

    @Override
    public AreaDamageAbility copy()
    {
        AreaDamageAbility ability = new AreaDamageAbility();
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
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
