package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;

public class CurlUpAbility extends Ability<CurlUpAbility>
{
    public Integer amplifier;
    public String soundEventId;

    private transient boolean curled;

    public CurlUpAbility()
    {
        type = "abilityCurlUp";
    }

    @Override
    public void addHooks()
    {
        if(amplifier == null) amplifier = 1;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(curled && player instanceof ServerPlayer)
        {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, amplifier, false, false, false));
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer))
        {
            return;
        }

        curled = !curled;

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.ARMOR_EQUIP_GENERIC.value();
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, curled ? 1.0F : 1.3F);
    }

    @Override
    public CurlUpAbility copy()
    {
        CurlUpAbility ability = new CurlUpAbility();
        ability.amplifier = this.amplifier;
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
