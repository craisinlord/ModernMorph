package com.craisinlord.morph.neoforge.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyToreterrorJumpShockwaveAbility extends BridgeAbility<AntarchyToreterrorJumpShockwaveAbility>
{
    public String nativeClassName;
    public Double radius;
    public Double damage;
    public Double knockback;
    public Boolean selfMotion;
    public Double selfMotionForward;
    public Double selfMotionUp;
    public Integer jumpTicks;

    public AntarchyToreterrorJumpShockwaveAbility()
    {
        type = "abilityAntarchyToreterrorJumpShockwave";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 100;
        if(radius == null) radius = 6.0D;
        if(damage == null) damage = 8.0D;
        if(knockback == null) knockback = 1.2D;
        if(selfMotion == null) selfMotion = true;
        if(selfMotionForward == null) selfMotionForward = 0.6D;
        if(selfMotionUp == null) selfMotionUp = 1.15D;
        if(jumpTicks == null) jumpTicks = 40;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        AntarchyToreterrorAnimationHelper.primeJump(this, player, livingInstance, nativeClassName, jumpTicks);
        if(Boolean.TRUE.equals(selfMotion))
        {
            Vec3 look = player.getViewVector(1.0F);
            player.setDeltaMovement(look.x * selfMotionForward, selfMotionUp, look.z * selfMotionForward);
            player.hurtMarked = true;
        }
        for(LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive()))
        {
            target.hurt(player.damageSources().mobAttack(player), damage.floatValue());
            Vec3 push = target.position().subtract(player.position());
            if(push.lengthSqr() > 1.0E-4D)
            {
                push = push.normalize().scale(knockback);
                target.push(push.x, 0.35D, push.z);
            }
        }
        return true;
    }

    @Override
    public AntarchyToreterrorJumpShockwaveAbility copy()
    {
        AntarchyToreterrorJumpShockwaveAbility ability = new AntarchyToreterrorJumpShockwaveAbility();
        copyBridgeFieldsTo(ability);
        ability.nativeClassName = this.nativeClassName;
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.selfMotion = this.selfMotion;
        ability.selfMotionForward = this.selfMotionForward;
        ability.selfMotionUp = this.selfMotionUp;
        ability.jumpTicks = this.jumpTicks;
        return ability;
    }
}
