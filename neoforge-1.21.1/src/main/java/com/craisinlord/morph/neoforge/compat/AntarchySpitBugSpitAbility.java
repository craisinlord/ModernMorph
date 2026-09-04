package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.content.entity.SpitBugProjectileEntity;
import com.craisinlord.antarchy.neoforge.registry.AntarchyNeoforgeEntites;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchySpitBugSpitAbility extends BridgeAbility<AntarchySpitBugSpitAbility>
{
    public Double range;
    public Double velocity;

    public AntarchySpitBugSpitAbility()
    {
        type = "abilityAntarchySpitBugSpit";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 55;
        if(range == null) range = 14.0D;
        if(velocity == null) velocity = 1.05D;
        if(animControllerName == null) animControllerName = "main_controller";
        if(animName == null) animName = "spit";
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        LivingEntity target = getLookTarget(player, range, 1.25D);
        Vec3 origin = player.position()
                .add(0.0D, player.getBbHeight() * 0.55D, 0.0D)
                .add(player.getViewVector(1.0F).scale(1.35D));
        Vec3 aimPoint = target != null ? target.getEyePosition().add(target.getDeltaMovement().scale(0.45D)) : player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
        Vec3 direction = aimPoint.subtract(origin);
        if(direction.lengthSqr() < 1.0E-6D)
        {
            return false;
        }
        direction = direction.normalize();

        SpitBugProjectileEntity projectile = new SpitBugProjectileEntity(AntarchyNeoforgeEntites.SPIT_BUG_PROJECTILE.get(), player, serverLevel);
        projectile.setPos(origin.x, origin.y, origin.z);
        projectile.shoot(direction.x, direction.y, direction.z, velocity.floatValue(), 0.0F);
        projectile.setYRot((float)(Mth.atan2(direction.z, direction.x) * (180.0D / Math.PI)) - 90.0F);
        projectile.setXRot((float)(-(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * (180.0D / Math.PI))));
        serverLevel.addFreshEntity(projectile);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AntarchySoundEvents.SPIT_BUG_SPIT.get(), SoundSource.PLAYERS, 1.0F, 0.85F + player.getRandom().nextFloat() * 0.15F);
        return true;
    }

    @Override
    public AntarchySpitBugSpitAbility copy()
    {
        AntarchySpitBugSpitAbility ability = new AntarchySpitBugSpitAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.velocity = this.velocity;
        return ability;
    }
}
