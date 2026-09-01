package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public class PetrifyAbility extends Ability<PetrifyAbility>
{
    public String effectId;
    public Double range;
    public Integer durationTicks;
    public Integer cooldown;
    public String soundEventId;

    public PetrifyAbility()
    {
        type = "abilityPetrify";
    }

    @Override
    public void addHooks()
    {
        if(range == null) range = 8.0;
        if(durationTicks == null) durationTicks = 100;
        if(cooldown == null) cooldown = 200;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.CARVED_PUMPKIN))
        {
            return;
        }

        AABB box = player.getBoundingBox().inflate(range);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));
        LivingEntity target = candidates.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);

        if(target == null)
        {
            return;
        }

        MobEffect effect = effectId != null
                ? BuiltInRegistries.MOB_EFFECT.getOptional(ResourceLocation.parse(effectId)).orElse(null)
                : null;

        if(effect != null)
        {
            target.addEffect(new MobEffectInstance(net.minecraft.core.Holder.direct(effect), durationTicks, 0, false, true, true));
        }
        else
        {
            target.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, durationTicks, 4, false, true, true));
            target.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, durationTicks, 2, false, true, true));
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.WARDEN_ROAR;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.CARVED_PUMPKIN, cooldown);
    }

    @Override
    public PetrifyAbility copy()
    {
        PetrifyAbility ability = new PetrifyAbility();
        ability.effectId = this.effectId;
        ability.range = this.range;
        ability.durationTicks = this.durationTicks;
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
