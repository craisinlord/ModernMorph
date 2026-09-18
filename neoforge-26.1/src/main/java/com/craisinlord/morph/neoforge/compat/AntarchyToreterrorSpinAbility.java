package com.craisinlord.morph.neoforge.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyToreterrorSpinAbility extends BridgeAbility<AntarchyToreterrorSpinAbility>
{
    public String nativeClassName;
    public Double radius;
    public Double damage;
    public Double knockback;
    public Integer spinTicks;

    public AntarchyToreterrorSpinAbility()
    {
        type = "abilityAntarchyToreterrorSpin";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 60;
        if(radius == null) radius = 2.5D;
        if(damage == null) damage = 5.0D;
        if(knockback == null) knockback = 0.8D;
        if(spinTicks == null) spinTicks = 45;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        AntarchyToreterrorAnimationHelper.primeSpin(this, player, livingInstance, nativeClassName, spinTicks);
        for(LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive()))
        {
            target.hurt(player.damageSources().mobAttack(player), damage.floatValue());
            Vec3 push = target.position().subtract(player.position());
            if(push.lengthSqr() > 1.0E-4D)
            {
                push = push.normalize().scale(knockback);
                target.push(push.x, 0.2D, push.z);
            }
        }
        return true;
    }

    @Override
    public AntarchyToreterrorSpinAbility copy()
    {
        AntarchyToreterrorSpinAbility ability = new AntarchyToreterrorSpinAbility();
        copyBridgeFieldsTo(ability);
        ability.nativeClassName = this.nativeClassName;
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.knockback = this.knockback;
        ability.spinTicks = this.spinTicks;
        return ability;
    }
}
