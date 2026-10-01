package com.craisinlord.morph.neoforge.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyBrutalflySpitAbility extends BridgeAbility<AntarchyBrutalflySpitAbility>
{
    private static final String BRUTALFLY_ORB_ID = "antarchy:brutalfly_orb";
    private static final String BRUTALFLY_ORB_CLASS = "com.craisinlord.antarchy.content.entity.brutalfly.BrutalflyOrbEntity";
    private static final String BRUTALFLY_SOUND_ID = "antarchy:brutalfly_spit";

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
            launchOrb(serverLevel, player, origin, target, "POISON", -8.0D);
            launchOrb(serverLevel, player, origin, target, "STICKY", 8.0D);
        }
        else
        {
            launchOrb(serverLevel, player, origin, target, player.getRandom().nextBoolean() ? "POISON" : "STICKY", 0.0D);
        }

        SoundEvent sound = resolveSound(BRUTALFLY_SOUND_ID);
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        }
        return true;
    }

    private void launchOrb(ServerLevel serverLevel, ServerPlayer player, Vec3 origin, LivingEntity target, String variantName, double yawOffsetDegrees)
    {
        Object orb = createOrb(serverLevel, player);
        if(orb == null)
        {
            return;
        }
        setOrbVariant(orb, variantName);
        moveEntity(orb, origin.x, origin.y, origin.z, player.getYRot(), player.getXRot());
        Vec3 shot = createShotVector(player, origin, target, yawOffsetDegrees);
        shootEntity(orb, shot, velocity.floatValue(), 0.0F);
        addFreshEntity(serverLevel, orb);
    }

    private Object createOrb(ServerLevel level, ServerPlayer player)
    {
        try
        {
            Class<?> orbClass = Class.forName(BRUTALFLY_ORB_CLASS);
            Object entityType = resolveEntityType(BRUTALFLY_ORB_ID).orElse(null);
            if(entityType == null)
            {
                return null;
            }
            return orbClass
                    .getConstructor(net.minecraft.world.entity.EntityType.class, net.minecraft.world.entity.LivingEntity.class, net.minecraft.world.level.Level.class)
                    .newInstance(entityType, player, level);
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
            return null;
        }
    }

    private void setOrbVariant(Object orb, String variantName)
    {
        if(orb == null)
        {
            return;
        }
        try
        {
            Class<?> variantClass = Class.forName(BRUTALFLY_ORB_CLASS + "$OrbVariant");
            @SuppressWarnings({ "rawtypes", "unchecked" })
            Object variant = Enum.valueOf((Class<? extends Enum>)variantClass.asSubclass(Enum.class), variantName);
            invokeAny(orb, new String[] { "setOrbVariant" }, new Class<?>[] { variantClass }, variant);
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
        }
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
