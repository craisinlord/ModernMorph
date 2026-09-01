package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class WardAbility extends Ability<WardAbility>
{
    public Double radius;
    public Integer durationTicks;
    public Integer amplifier;
    public Integer cooldown;
    public String soundEventId;

    public WardAbility()
    {
        type = "abilityWard";
    }

    @Override
    public void addHooks()
    {
        if(radius == null) radius = 6.0;
        if(durationTicks == null) durationTicks = 200;
        if(amplifier == null) amplifier = 0;
        if(cooldown == null) cooldown = 300;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.TOTEM_OF_UNDYING))
        {
            return;
        }

        AABB box = player.getBoundingBox().inflate(radius);
        List<Player> targets = player.level().getEntitiesOfClass(Player.class, box, p -> true);

        for(Player target : targets)
        {
            target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, durationTicks, amplifier, false, true, true));
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.BEACON_ACTIVATE;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.TOTEM_OF_UNDYING, cooldown);
    }

    @Override
    public WardAbility copy()
    {
        WardAbility ability = new WardAbility();
        ability.radius = this.radius;
        ability.durationTicks = this.durationTicks;
        ability.amplifier = this.amplifier;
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
