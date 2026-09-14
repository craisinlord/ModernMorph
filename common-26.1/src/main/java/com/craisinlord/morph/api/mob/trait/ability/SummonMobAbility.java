package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;

public class SummonMobAbility extends Ability<SummonMobAbility>
{
    public String mobEntityId;
    public Integer count;
    public Double spawnRadius;
    public String animControllerName;
    public String animName;
    public String soundEventId;

    public SummonMobAbility()
    {
        type = "abilitySummonMob";
    }

    @Override
    public void addHooks()
    {
        if(count == null) count = 2;
        if(spawnRadius == null) spawnRadius = 3.0;
        if(cooldown == null) cooldown = 400;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer serverPlayer) || mobEntityId == null)
        {
            return;
        }

        if(isOnCooldown())
        {
            sendCooldownMessage();
            return;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(mobEntityId)).orElse(null);
        if(entityType == null || !(player.level() instanceof ServerLevel serverLevel))
        {
            return;
        }

        for(int i = 0; i < count; i++)
        {
            Entity spawned = entityType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
            if(!(spawned instanceof Mob mob))
            {
                continue;
            }

            double angle = (Math.PI * 2 / count) * i;
            double x = player.getX() + Math.cos(angle) * spawnRadius;
            double z = player.getZ() + Math.sin(angle) * spawnRadius;
            mob.setPos(x, player.getY(), z);
            mob.setYRot(player.getYRot());
            mob.setXRot(0.0F);
            mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
            serverLevel.addFreshEntity(mob);
        }

        if(animName != null)
        {
            triggerAnimation(animControllerName == null ? "controller" : animControllerName, animName);
        }

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.EVOKER_CAST_SPELL;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        startCooldown();
    }

    @Override
    public SummonMobAbility copy()
    {
        SummonMobAbility ability = new SummonMobAbility();
        ability.mobEntityId = this.mobEntityId;
        ability.count = this.count;
        ability.spawnRadius = this.spawnRadius;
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
