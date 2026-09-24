package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.config.AntarchySettings;
import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.neoforge.registry.AntarchyNeoforgeEntites;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyEmperorScorpionHardenAbility extends BridgeAbility<AntarchyEmperorScorpionHardenAbility>
{
    public Integer durationTicks;
    public Integer summonCount;
    public Double summonRadius;

    public AntarchyEmperorScorpionHardenAbility()
    {
        type = "abilityAntarchyEmperorScorpionHarden";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = AntarchySettings.emperorScorpionHardenCooldownTicks();
        if(durationTicks == null) durationTicks = 150;
        if(summonCount == null) summonCount = AntarchySettings.emperorScorpionMaxSummonedScorpions();
        if(summonRadius == null) summonRadius = 4.0D;
        if(animControllerName == null) animControllerName = "main";
        if(animName == null) animName = "harden";
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, durationTicks, 3, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, durationTicks, 0, false, true));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), SoundSource.PLAYERS, 1.0F, 0.95F + player.getRandom().nextFloat() * 0.05F);

        LivingEntity target = getLookTarget(player, 24.0D, 1.5D);
        int count = Math.max(0, summonCount);
        for(int i = 0; i < count; i++)
        {
            spawnMinion(serverLevel, player, target, i, count);
        }
        return true;
    }

    private void spawnMinion(ServerLevel level, ServerPlayer player, LivingEntity target, int index, int count)
    {
        LivingEntity scorpion = AntarchyNeoforgeEntites.SCORPION.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if(scorpion == null)
        {
            return;
        }

        double angle = (Math.PI * 2.0D * index) / Math.max(1, count);
        Vec3 pos = player.position().add(Math.cos(angle) * summonRadius, 0.0D, Math.sin(angle) * summonRadius);
        moveEntity(scorpion, pos.x, player.getY(), pos.z, player.getYRot(), 0.0F);
        invokeAny(scorpion, new String[] { "setSummonOwner" }, new Class<?>[] { java.util.UUID.class }, player.getUUID());
        if(target != null && scorpion instanceof net.minecraft.world.entity.Mob mob)
        {
            mob.setTarget(target);
        }
        addFreshEntity(level, scorpion);
    }

    @Override
    public AntarchyEmperorScorpionHardenAbility copy()
    {
        AntarchyEmperorScorpionHardenAbility ability = new AntarchyEmperorScorpionHardenAbility();
        copyBridgeFieldsTo(ability);
        ability.durationTicks = this.durationTicks;
        ability.summonCount = this.summonCount;
        ability.summonRadius = this.summonRadius;
        return ability;
    }
}
