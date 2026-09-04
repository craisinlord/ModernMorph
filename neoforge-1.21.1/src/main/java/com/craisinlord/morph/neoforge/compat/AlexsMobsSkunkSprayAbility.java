package com.craisinlord.morph.neoforge.compat;

import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class AlexsMobsSkunkSprayAbility extends BridgeAbility<AlexsMobsSkunkSprayAbility>
{
    public Double range;
    public Integer duration;

    public AlexsMobsSkunkSprayAbility()
    {
        type = "abilityAlexsMobsSkunkSpray";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 120;
        if(range == null) range = 8.0D;
        if(duration == null) duration = 160;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        LivingEntity target = getLookTarget(player, range, 2.0D);
        if(target != null)
        {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration, 0));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AMSoundRegistry.SKUNK_SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public AlexsMobsSkunkSprayAbility copy()
    {
        AlexsMobsSkunkSprayAbility ability = new AlexsMobsSkunkSprayAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.duration = this.duration;
        return ability;
    }
}
