package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DashAbility extends Ability<DashAbility>
{
    public Double speed;
    public Integer durationTicks;
    public Double damage;
    public Double knockback;
    public Double radius;
    public Boolean breakBlocks;
    public Double maxBreakHardness;
    public Integer cooldown;
    public String soundEventId;

    private transient boolean dashing;
    private transient int ticksRemaining;
    private transient Vec3 direction;
    private transient Set<LivingEntity> hitEntities;

    public DashAbility()
    {
        type = "abilityDash";
    }

    @Override
    public void addHooks()
    {
        if(speed == null) speed = 1.6;
        if(durationTicks == null) durationTicks = 10;
        if(damage == null) damage = 6.0;
        if(knockback == null) knockback = 0.8;
        if(radius == null) radius = 1.2;
        if(breakBlocks == null) breakBlocks = true;
        if(maxBreakHardness == null) maxBreakHardness = 3.0;
        if(cooldown == null) cooldown = 60;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(!dashing || !(player instanceof ServerPlayer serverPlayer))
        {
            return;
        }

        if(breakBlocks)
        {
            breakBlocksAhead();
        }

        player.setDeltaMovement(direction.scale(speed).add(0, player.getDeltaMovement().y, 0));
        player.hurtMarked = true;

        AABB box = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));
        for(LivingEntity target : targets)
        {
            if(hitEntities.add(target))
            {
                target.hurt(player.damageSources().playerAttack(serverPlayer), damage.floatValue());
                Vec3 push = target.position().subtract(player.position());
                if(push.lengthSqr() > 1.0E-4)
                {
                    push = push.normalize().scale(knockback);
                    target.setDeltaMovement(target.getDeltaMovement().add(push.x, 0.2, push.z));
                    target.hurtMarked = true;
                }
            }
        }

        ticksRemaining--;
        if(ticksRemaining <= 0)
        {
            dashing = false;
        }
    }

    private void breakBlocksAhead()
    {
        BlockPos center = BlockPos.containing(player.position().add(direction.scale(0.9)));
        for(int dy = 0; dy <= 1; dy++)
        {
            BlockPos pos = center.above(dy);
            BlockState state = player.level().getBlockState(pos);
            float hardness = state.getDestroySpeed(player.level(), pos);
            if(!state.isAir() && hardness >= 0 && hardness <= maxBreakHardness)
            {
                player.level().destroyBlock(pos, true, player);
            }
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || dashing || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.LEATHER_BOOTS))
        {
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if(flat.lengthSqr() < 1.0E-4)
        {
            return;
        }

        direction = flat.normalize();
        dashing = true;
        ticksRemaining = durationTicks;
        hitEntities = new HashSet<>();

        SoundEvent sound = soundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.PLAYER_ATTACK_SWEEP;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.LEATHER_BOOTS, cooldown);
    }

    @Override
    public DashAbility copy()
    {
        DashAbility ability = new DashAbility();
        ability.speed = this.speed;
        ability.durationTicks = this.durationTicks;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.radius = this.radius;
        ability.breakBlocks = this.breakBlocks;
        ability.maxBreakHardness = this.maxBreakHardness;
        ability.cooldown = this.cooldown;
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
