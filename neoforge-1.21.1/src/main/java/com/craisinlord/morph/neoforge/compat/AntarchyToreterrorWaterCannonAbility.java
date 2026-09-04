package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.config.AntarchySettings;
import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.content.entity.WaterBombEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyToreterrorWaterCannonAbility extends BridgeAbility<AntarchyToreterrorWaterCannonAbility>
{
    public Double range;
    public Double minSpeed;
    public Integer count;
    public Boolean huge;
    public String nativeClassName;

    public AntarchyToreterrorWaterCannonAbility()
    {
        type = "abilityAntarchyToreterrorWaterCannon";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 10;
        if(range == null) range = 25.0D;
        if(minSpeed == null) minSpeed = 1.5D;
        if(count == null) count = 1;
        if(huge == null) huge = false;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        AntarchyToreterrorAnimationHelper.primeShoot(this, player, livingInstance, nativeClassName);
        LivingEntity target = getLookTarget(player, range, 1.25D);
        Vec3 from = new Vec3(player.getX(), player.getEyeY(), player.getZ());
        Vec3 to = target != null ? target.getEyePosition() : player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
        Vec3 baseVelocity = calcLaunchVelocity(from, to, minSpeed);
        int shots = Math.max(1, count);

        for(int i = 0; i < shots; i++)
        {
            double spread = shots > 1 ? (i - (shots - 1) / 2.0D) * 0.15D : 0.0D;
            Vec3 velocity = new Vec3(baseVelocity.x + spread, baseVelocity.y, baseVelocity.z - spread);
            WaterBombEntity bomb = new WaterBombEntity(serverLevel, player, Boolean.TRUE.equals(huge));
            bomb.setPos(from.x, from.y, from.z);
            bomb.setDeltaMovement(velocity);
            bomb.hasImpulse = true;
            serverLevel.addFreshEntity(bomb);
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AntarchySoundEvents.WATER_CANNON_FIRE.get(), SoundSource.PLAYERS, 0.8F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        return true;
    }

    private Vec3 calcLaunchVelocity(Vec3 from, Vec3 to, double minimumSpeed)
    {
        Vec3 diff = to.subtract(from);
        double horizontalDistance = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        double travelTicks = Math.max(8.0D, horizontalDistance / minimumSpeed);
        double vx = diff.x / travelTicks;
        double vz = diff.z / travelTicks;
        double vy = diff.y / travelTicks + 0.5D * AntarchySettings.waterBombGravity() * travelTicks;
        return new Vec3(vx, vy, vz);
    }

    @Override
    public AntarchyToreterrorWaterCannonAbility copy()
    {
        AntarchyToreterrorWaterCannonAbility ability = new AntarchyToreterrorWaterCannonAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.minSpeed = this.minSpeed;
        ability.count = this.count;
        ability.huge = this.huge;
        ability.nativeClassName = this.nativeClassName;
        return ability;
    }
}
