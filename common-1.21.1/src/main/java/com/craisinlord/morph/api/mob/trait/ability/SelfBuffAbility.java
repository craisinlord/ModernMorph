package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;

public class SelfBuffAbility extends Ability<SelfBuffAbility>
{
    public String effectId;
    public Integer durationTicks;
    public Integer amplifier;
    public Integer cooldown;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public SelfBuffAbility()
    {
        type = "abilitySelfBuff";
    }

    @Override
    public void addHooks()
    {
        if(durationTicks == null) durationTicks = 200;
        if(amplifier == null) amplifier = 0;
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
        if(!isDown || !(player instanceof ServerPlayer) || effectId == null || player.getCooldowns().isOnCooldown(Items.GLOWSTONE_DUST))
        {
            return;
        }

        MobEffect effect = BuiltInRegistries.MOB_EFFECT.getOptional(ResourceLocation.parse(effectId)).orElse(null);
        if(effect == null)
        {
            return;
        }

        player.addEffect(new MobEffectInstance(net.minecraft.core.Holder.direct(effect), durationTicks, amplifier, false, true, true));

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.PLAYER_LEVELUP;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.GLOWSTONE_DUST, cooldown);
    }

    @Override
    public SelfBuffAbility copy()
    {
        SelfBuffAbility ability = new SelfBuffAbility();
        ability.effectId = this.effectId;
        ability.durationTicks = this.durationTicks;
        ability.amplifier = this.amplifier;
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
