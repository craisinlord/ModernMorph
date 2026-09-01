package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class SpinAttackAbility extends Ability<SpinAttackAbility>
{
    public Integer enterTicks;
    public Integer loopTicks;
    public Integer exitTicks;
    public Integer hitIntervalTicks;
    public Double radius;
    public Double damage;
    public Integer cooldown;
    public String animControllerName;
    public String enterAnimName;
    public String loopAnimName;
    public String exitAnimName;
    public String soundEventId;

    private enum Phase { NONE, ENTER, LOOP, EXIT }

    private transient Phase phase = Phase.NONE;
    private transient int ticksInPhase;
    private transient int ticksSinceLastHit;

    public SpinAttackAbility()
    {
        type = "abilitySpinAttack";
    }

    @Override
    public void addHooks()
    {
        if(enterTicks == null) enterTicks = 5;
        if(loopTicks == null) loopTicks = 30;
        if(exitTicks == null) exitTicks = 10;
        if(hitIntervalTicks == null) hitIntervalTicks = 5;
        if(radius == null) radius = 2.5;
        if(damage == null) damage = 5.0;
        if(cooldown == null) cooldown = 60;
        if(animControllerName == null) animControllerName = "controller";
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(phase == Phase.NONE || !(player instanceof ServerPlayer))
        {
            return;
        }

        ticksInPhase--;

        if(phase == Phase.LOOP)
        {
            ticksSinceLastHit++;
            if(ticksSinceLastHit >= hitIntervalTicks)
            {
                ticksSinceLastHit = 0;
                applySpinDamage();
            }
        }

        if(ticksInPhase <= 0)
        {
            advancePhase();
        }
    }

    private void advancePhase()
    {
        switch(phase)
        {
            case ENTER ->
            {
                phase = Phase.LOOP;
                ticksInPhase = loopTicks;
                ticksSinceLastHit = 0;
                if(loopAnimName != null)
                {
                    triggerAnimation(animControllerName, loopAnimName);
                }
            }
            case LOOP ->
            {
                phase = Phase.EXIT;
                ticksInPhase = exitTicks;
                if(exitAnimName != null)
                {
                    triggerAnimation(animControllerName, exitAnimName);
                }
            }
            case EXIT ->
            {
                phase = Phase.NONE;
                player.getCooldowns().addCooldown(Items.SHIELD, cooldown);
            }
            default -> phase = Phase.NONE;
        }
    }

    private void applySpinDamage()
    {
        AABB box = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && EntitySelector.NO_SPECTATORS.test(e));
        for(LivingEntity target : targets)
        {
            if(player.distanceTo(target) <= radius)
            {
                target.hurt(player.damageSources().playerAttack((ServerPlayer)player), damage.floatValue());
            }
        }
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || phase != Phase.NONE || !(player instanceof ServerPlayer) || player.getCooldowns().isOnCooldown(Items.SHIELD))
        {
            return;
        }

        phase = Phase.ENTER;
        ticksInPhase = enterTicks;

        if(enterAnimName != null)
        {
            triggerAnimation(animControllerName, enterAnimName);
        }

        net.minecraft.sounds.SoundEvent sound = soundEventId != null
                ? net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(net.minecraft.resources.ResourceLocation.parse(soundEventId)).orElse(null)
                : null;
        if(sound == null)
        {
            sound = SoundEvents.PLAYER_ATTACK_SWEEP;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public SpinAttackAbility copy()
    {
        SpinAttackAbility ability = new SpinAttackAbility();
        ability.enterTicks = this.enterTicks;
        ability.loopTicks = this.loopTicks;
        ability.exitTicks = this.exitTicks;
        ability.hitIntervalTicks = this.hitIntervalTicks;
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.cooldown = this.cooldown;
        ability.animControllerName = this.animControllerName;
        ability.enterAnimName = this.enterAnimName;
        ability.loopAnimName = this.loopAnimName;
        ability.exitAnimName = this.exitAnimName;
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
