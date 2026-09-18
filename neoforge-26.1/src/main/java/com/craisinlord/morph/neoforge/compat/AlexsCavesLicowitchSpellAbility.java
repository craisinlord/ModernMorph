package com.craisinlord.morph.neoforge.compat;

import com.github.alexmodguy.alexscaves.server.entity.living.LicowitchEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;

public class AlexsCavesLicowitchSpellAbility extends BridgeAbility<AlexsCavesLicowitchSpellAbility>
{
    public Double range;

    public AlexsCavesLicowitchSpellAbility()
    {
        type = "abilityAlexsCavesLicowitchSpell";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 140;
        if(range == null) range = 16.0D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel level))
        {
            return false;
        }
        LivingEntity target = getLookTarget(player, range, 1.5D);
        if(livingInstance instanceof LicowitchEntity licowitch)
        {
            setNativeAnimation(licowitch, "ANIMATION_SPELL_0");
            syncNativeState(player, com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimField("ANIMATION_SPELL_0"));
            Object created = invokeNativeMethod(licowitch, "createRandomPossessedMob", new Class<?>[0]);
            Mob possessed = created instanceof Mob mob ? mob : null;
            if(possessed != null)
            {
                moveEntity(possessed, player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
                possessed.finalizeSpawn(level, level.getCurrentDifficultyAt(possessed.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                if(target != null)
                {
                    possessed.setTarget(target);
                }
                level.addFreshEntity(possessed);
                invokeNativeMethod(licowitch, "addPossessedUUID", new Class<?>[] { java.util.UUID.class }, possessed.getUUID());
            }
        }
        if(target != null)
        {
            target.hurt(level.damageSources().source(DamageTypes.MAGIC, player), 5.0F);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.LICOWITCH_CAST_HEX.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public AlexsCavesLicowitchSpellAbility copy()
    {
        AlexsCavesLicowitchSpellAbility ability = new AlexsCavesLicowitchSpellAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        return ability;
    }
}
