package com.craisinlord.morph.neoforge.compat;

import com.iafenvoy.iceandfire.entity.GorgonEntity;
import com.iafenvoy.iceandfire.registry.IafSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class IceAndFireGorgonPetrifyAbility extends BridgeAbility<IceAndFireGorgonPetrifyAbility>
{
    public Double range;

    public IceAndFireGorgonPetrifyAbility()
    {
        type = "abilityIceAndFireGorgonPetrify";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 200;
        if(range == null) range = 10.0D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel) || !(getLookTarget(player, range, 1.5D) instanceof LivingEntity target))
        {
            return false;
        }
        if(livingInstance instanceof GorgonEntity gorgon)
        {
            setNativeAnimation(gorgon, "ANIMATION_SCARE");
            syncNativeState(player, com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimField("ANIMATION_SCARE"));
            invokeNativeMethod(gorgon, "forcePreyToLook", new Class<?>[] { LivingEntity.class }, target);
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 3));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 160, 3));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), IafSounds.GORGON_PETRIFY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public IceAndFireGorgonPetrifyAbility copy()
    {
        IceAndFireGorgonPetrifyAbility ability = new IceAndFireGorgonPetrifyAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        return ability;
    }
}
