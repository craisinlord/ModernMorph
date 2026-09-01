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

import java.util.List;

public class BurrowAbility extends Ability<BurrowAbility>
{
    public Double speed;
    public Integer durationTicks;
    public Double maxBreakHardness;
    public Double emergeRadius;
    public Double emergeDamage;
    public Double emergeKnockback;
    public Integer cooldown;
    public String enterSoundEventId;
    public String emergeSoundEventId;

    private transient boolean burrowed;
    private transient int ticksRemaining;
    private transient Vec3 direction;

    public BurrowAbility()
    {
        type = "abilityBurrow";
    }

    @Override
    public void addHooks()
    {
        if(speed == null) speed = 1.1;
        if(durationTicks == null) durationTicks = 40;
        if(maxBreakHardness == null) maxBreakHardness = 3.0;
        if(emergeRadius == null) emergeRadius = 3.0;
        if(emergeDamage == null) emergeDamage = 7.0;
        if(emergeKnockback == null) emergeKnockback = 0.9;
        if(cooldown == null) cooldown = 100;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(!burrowed || !(player instanceof ServerPlayer))
        {
            return;
        }

        tunnelAhead();

        player.setDeltaMovement(direction.scale(speed).add(0, -0.05, 0));
        player.hurtMarked = true;

        ticksRemaining--;
        if(ticksRemaining <= 0)
        {
            emerge();
        }
    }

    private void tunnelAhead()
    {
        BlockPos center = BlockPos.containing(player.position().add(direction.scale(0.9)));
        for(int dy = -1; dy <= 1; dy++)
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

    private void emerge()
    {
        burrowed = false;
        player.setInvisible(false);

        if(player instanceof ServerPlayer serverPlayer)
        {
            AABB box = player.getBoundingBox().inflate(emergeRadius);
            List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));
            for(LivingEntity target : targets)
            {
                if(player.distanceTo(target) <= emergeRadius)
                {
                    target.hurt(player.damageSources().playerAttack(serverPlayer), emergeDamage.floatValue());
                    Vec3 push = target.position().subtract(player.position());
                    if(push.lengthSqr() > 1.0E-4)
                    {
                        push = push.normalize().scale(emergeKnockback);
                        target.setDeltaMovement(target.getDeltaMovement().add(push.x, 0.4, push.z));
                        target.hurtMarked = true;
                    }
                }
            }
        }

        SoundEvent sound = emergeSoundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(emergeSoundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.GENERIC_EXPLODE.value();
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(Items.IRON_SHOVEL, cooldown);
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || burrowed || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.IRON_SHOVEL))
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
        burrowed = true;
        ticksRemaining = durationTicks;
        player.setInvisible(true);

        SoundEvent sound = enterSoundEventId != null
                ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(enterSoundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.PLAYER_ATTACK_SWEEP;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    @Override
    public BurrowAbility copy()
    {
        BurrowAbility ability = new BurrowAbility();
        ability.speed = this.speed;
        ability.durationTicks = this.durationTicks;
        ability.maxBreakHardness = this.maxBreakHardness;
        ability.emergeRadius = this.emergeRadius;
        ability.emergeDamage = this.emergeDamage;
        ability.emergeKnockback = this.emergeKnockback;
        ability.cooldown = this.cooldown;
        ability.enterSoundEventId = this.enterSoundEventId;
        ability.emergeSoundEventId = this.emergeSoundEventId;
        ability.slot = this.slot;
        return ability;
    }

    @Override
    public boolean isActive()
    {
        return true;
    }
}
