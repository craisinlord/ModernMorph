package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.content.entity.brutalfly.BrutalflyOrbEntity;
import com.craisinlord.antarchy.neoforge.registry.AntarchyNeoforgeEntites;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyBrutalflySpitAbility extends BridgeAbility<AntarchyBrutalflySpitAbility>
{
    public Double range;
    public Double velocity;
    public Boolean twinShot;

    public AntarchyBrutalflySpitAbility()
    {
        type = "abilityAntarchyBrutalflySpit";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 42;
        if(range == null) range = 20.0D;
        if(velocity == null) velocity = 0.95D;
        if(twinShot == null) twinShot = false;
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

        LivingEntity target = getLookTarget(player, range, 1.5D);
        Vec3 origin = player.position()
                .add(0.0D, player.getBbHeight() * 0.58D, 0.0D)
                .add(player.getViewVector(1.0F).scale(2.3D));

        if(Boolean.TRUE.equals(twinShot))
        {
            launchOrb(serverLevel, player, origin, target, BrutalflyOrbEntity.OrbVariant.POISON, -8.0D);
            launchOrb(serverLevel, player, origin, target, BrutalflyOrbEntity.OrbVariant.STICKY, 8.0D);
        }
        else
        {
            BrutalflyOrbEntity.OrbVariant variant = player.getRandom().nextBoolean()
                    ? BrutalflyOrbEntity.OrbVariant.POISON
                    : BrutalflyOrbEntity.OrbVariant.STICKY;
            launchOrb(serverLevel, player, origin, target, variant, 0.0D);
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AntarchySoundEvents.BRUTALFLY_SPIT.get(), SoundSource.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        return true;
    }

    private void launchOrb(ServerLevel serverLevel, ServerPlayer player, Vec3 origin, LivingEntity target, BrutalflyOrbEntity.OrbVariant variant, double yawOffsetDegrees)
    {
        BrutalflyOrbEntity orb = new BrutalflyOrbEntity(AntarchyNeoforgeEntites.BRUTALFLY_ORB.get(), player, serverLevel);
        orb.setOrbVariant(variant);
        orb.moveTo(origin.x, origin.y, origin.z, player.getYRot(), player.getXRot());
        Vec3 shot = createShotVector(player, origin, target, yawOffsetDegrees);
        orb.shoot(shot.x, shot.y, shot.z, velocity.floatValue(), 0.0F);
        serverLevel.addFreshEntity(orb);
    }

    private Vec3 createShotVector(ServerPlayer player, Vec3 origin, LivingEntity target, double yawOffsetDegrees)
    {
        Vec3 aimPoint = target != null
                ? target.position().add(target.getDeltaMovement().scale(6.0D))
                : player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
        Vec3 direction = aimPoint.subtract(origin).normalize();
        if(yawOffsetDegrees == 0.0D)
        {
            return direction;
        }

        double radians = Math.toRadians(yawOffsetDegrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(
                direction.x * cos - direction.z * sin,
                direction.y,
                direction.x * sin + direction.z * cos
        ).normalize();
    }

    @Override
    public AntarchyBrutalflySpitAbility copy()
    {
        AntarchyBrutalflySpitAbility ability = new AntarchyBrutalflySpitAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.velocity = this.velocity;
        ability.twinShot = this.twinShot;
        return ability;
    }
}
