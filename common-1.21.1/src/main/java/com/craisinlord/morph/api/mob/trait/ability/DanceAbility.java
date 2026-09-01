package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;

public class DanceAbility extends Ability<DanceAbility>
{
    public Integer cooldown;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public DanceAbility()
    {
        type = "abilityDance";
    }

    @Override
    public void addHooks()
    {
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
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.MUSIC_DISC_CAT))
        {
            return;
        }

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        player.getCooldowns().addCooldown(Items.MUSIC_DISC_CAT, cooldown);
    }

    @Override
    public DanceAbility copy()
    {
        DanceAbility ability = new DanceAbility();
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
