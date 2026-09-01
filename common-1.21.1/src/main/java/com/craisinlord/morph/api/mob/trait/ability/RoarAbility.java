package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class RoarAbility extends Ability<RoarAbility>
{
    public Integer cooldown;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public RoarAbility()
    {
        type = "abilityRoar";
    }

    @Override
    public void addHooks()
    {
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
        if(!isDown || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.GOAT_HORN))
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
        if(sound == null)
        {
            sound = SoundEvents.ENDER_DRAGON_GROWL;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 2.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.GOAT_HORN, cooldown);
    }

    @Override
    public RoarAbility copy()
    {
        RoarAbility ability = new RoarAbility();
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
