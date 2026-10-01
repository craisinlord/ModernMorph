package com.craisinlord.morph.neoforge.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyToreterrorWaterCannonAbility extends BridgeAbility<AntarchyToreterrorWaterCannonAbility>
{
    private static final String WATER_BOMB_CLASS = "com.craisinlord.antarchy.content.entity.WaterBombEntity";
    private static final String WATER_CANNON_SOUND_ID = "antarchy:water_cannon_fire";
    private static final double WATER_BOMB_GRAVITY = 0.12D;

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
            Object bomb = createWaterBomb(serverLevel, player);
            if(bomb == null)
            {
                continue;
            }
            positionEntity(bomb, from.x, from.y, from.z);
            setEntityDeltaMovement(bomb, velocity);
            invokeAny(bomb, new String[] { "setOwner" }, new Class<?>[] { net.minecraft.world.entity.Entity.class }, player);
            addFreshEntity(serverLevel, bomb);
        }

        SoundEvent sound = resolveSound(WATER_CANNON_SOUND_ID);
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.8F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        }
        return true;
    }

    private Vec3 calcLaunchVelocity(Vec3 from, Vec3 to, double minimumSpeed)
    {
        Vec3 diff = to.subtract(from);
        double horizontalDistance = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        double travelTicks = Math.max(8.0D, horizontalDistance / minimumSpeed);
        double vx = diff.x / travelTicks;
        double vz = diff.z / travelTicks;
        double vy = diff.y / travelTicks + 0.5D * WATER_BOMB_GRAVITY * travelTicks;
        return new Vec3(vx, vy, vz);
    }

    private Object createWaterBomb(ServerLevel level, ServerPlayer player)
    {
        try
        {
            return Class.forName(WATER_BOMB_CLASS)
                    .getConstructor(ServerLevel.class, net.minecraft.world.entity.LivingEntity.class, boolean.class)
                    .newInstance(level, player, Boolean.TRUE.equals(huge));
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
            return null;
        }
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
