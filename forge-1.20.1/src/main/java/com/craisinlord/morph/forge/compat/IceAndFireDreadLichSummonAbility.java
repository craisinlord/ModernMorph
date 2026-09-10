package com.craisinlord.morph.forge.compat;

import com.iafenvoy.iceandfire.entity.EntityDreadLich;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

public class IceAndFireDreadLichSummonAbility extends BridgeAbility<IceAndFireDreadLichSummonAbility>
{
    public Double range;
    public Integer count;
    public Double spawnRadius;

    public IceAndFireDreadLichSummonAbility()
    {
        type = "abilityIceAndFireDreadLichSummon";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 180;
        if(range == null) range = 16.0D;
        if(count == null) count = 2;
        if(spawnRadius == null) spawnRadius = 4.0D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel level))
        {
            return false;
        }
        LivingEntity target = getLookTarget(player, range, 1.4D);
        if(livingInstance instanceof EntityDreadLich lich)
        {
            setNativeAnimation(lich, "ANIMATION_SUMMON");
            if(target != null)
            {
                invokeNativeMethod(lich, "performRangedAttack", new Class<?>[] { LivingEntity.class, float.class }, target, 1.0F);
            }
            Object minionCount = invokeNativeMethod(lich, "getMinionCount", new Class<?>[0]);
            int currentMinionCount = minionCount instanceof Integer value ? value : 0;
            invokeNativeMethod(lich, "setMinionCount", new Class<?>[] { int.class }, Math.max(currentMinionCount, count));
        }
        EntityType<?> thrallType = BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation("iceandfire:dread_thrall")).orElse(null);
        if(thrallType == null)
        {
            return false;
        }
        for(int i = 0; i < count; i++)
        {
            Entity entity = thrallType.create(level);
            if(entity == null)
            {
                continue;
            }
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 1.0D + player.getRandom().nextDouble() * spawnRadius;
            entity.moveTo(player.getX() + Math.cos(angle) * distance, player.getY(), player.getZ() + Math.sin(angle) * distance, player.getYRot(), 0.0F);
            if(entity instanceof Mob mob)
            {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                if(target != null)
                {
                    mob.setTarget(target);
                }
            }
            level.addFreshEntity(entity);
        }
        SoundEvent sound = resolveSound("iceandfire:dread_lich_summon");
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public IceAndFireDreadLichSummonAbility copy()
    {
        IceAndFireDreadLichSummonAbility ability = new IceAndFireDreadLichSummonAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.count = this.count;
        ability.spawnRadius = this.spawnRadius;
        return ability;
    }
}

