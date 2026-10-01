package com.craisinlord.morph.neoforge.compat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AntarchyNightmarePortalAbility extends BridgeAbility<AntarchyNightmarePortalAbility>
{
    private static final String NIGHTMARE_PORTAL_ID = "antarchy:nightmare_portal";
    private static final String NIGHTMARE_PORTAL_CLASS = "com.craisinlord.antarchy.content.entity.nightmare.NightmarePortalEntity";
    private static final int PORTAL_LIFETIME_TICKS = 84;

    public Double distance;
    public Double exitBackOffset;
    public Double exitSideOffset;
    public Integer travelTicks;
    public Double damage;
    public Double damageRadius;

    private transient int pendingTravelTicks;
    private transient Vec3 pendingExitPos;

    public AntarchyNightmarePortalAbility()
    {
        type = "abilityAntarchyNightmarePortal";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 300;
        if(distance == null) distance = 24.0D;
        if(exitBackOffset == null) exitBackOffset = 15.0D;
        if(exitSideOffset == null) exitSideOffset = 4.5D;
        if(travelTicks == null) travelTicks = 36;
        if(damage == null) damage = 8.0D;
        if(damageRadius == null) damageRadius = 2.6D;
        if(animControllerName == null) animControllerName = "special_controller";
        if(animName == null) animName = "portal_enter";
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
        if(!(player instanceof ServerPlayer serverPlayer) || pendingTravelTicks <= 0)
        {
            return;
        }

        pendingTravelTicks--;
        if(pendingTravelTicks > 0)
        {
            return;
        }

        if(pendingExitPos != null && serverPlayer.level() instanceof ServerLevel serverLevel)
        {
            serverPlayer.teleportTo(serverLevel, pendingExitPos.x, pendingExitPos.y, pendingExitPos.z, serverPlayer.getYRot(), serverPlayer.getXRot());
            triggerAnimation(animControllerName == null ? "special_controller" : animControllerName, "portal_out");
            serverLevel.playSound(null, pendingExitPos.x, pendingExitPos.y, pendingExitPos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 0.75F + serverPlayer.getRandom().nextFloat() * 0.15F);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pendingExitPos.x, pendingExitPos.y + 1.0D, pendingExitPos.z, 24, 0.7D, 0.9D, 0.7D, 0.04D);
            applyExitHit(serverLevel, serverPlayer, pendingExitPos);
        }
        pendingExitPos = null;
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        Vec3 entryPos = player.position().add(player.getViewVector(1.0F).multiply(1.6D, 0.0D, 1.6D));
        LivingEntity target = getLookTarget(player, distance, 1.5D);
        Vec3 exitPos = findPortalExitPos(player, target, entryPos);
        if(exitPos == null)
        {
            return false;
        }

        spawnPortal(serverLevel, entryPos, player.getYRot());
        spawnPortal(serverLevel, exitPos, player.getYRot());
        pendingExitPos = exitPos;
        pendingTravelTicks = Math.max(1, travelTicks);
        player.setDeltaMovement(Vec3.ZERO);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.22F, 0.95F + player.getRandom().nextFloat() * 0.1F);
        return true;
    }

    private Vec3 findPortalExitPos(ServerPlayer player, LivingEntity target, Vec3 entryPos)
    {
        Vec3 baseForward = target != null ? target.getLookAngle().multiply(1.0D, 0.0D, 1.0D) : player.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        if(baseForward.lengthSqr() < 1.0E-4D)
        {
            baseForward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        Vec3 forward = baseForward.normalize();
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 anchor = target != null ? target.position() : player.position().add(player.getViewVector(1.0F).scale(distance));
        Vec3[] candidates = new Vec3[] {
                anchor.subtract(forward.scale(exitBackOffset)),
                anchor.subtract(forward.scale(exitBackOffset)).add(0.0D, 3.0D, 0.0D),
                anchor.subtract(forward.scale(exitBackOffset)).add(right.scale(exitSideOffset)),
                anchor.subtract(forward.scale(exitBackOffset)).subtract(right.scale(exitSideOffset))
        };
        for(Vec3 candidate : candidates)
        {
            Vec3 adjusted = findValidPortalPosition(player, candidate);
            if(adjusted != null && adjusted.distanceToSqr(entryPos) >= 225.0D)
            {
                return adjusted;
            }
        }
        return null;
    }

    private Vec3 findValidPortalPosition(ServerPlayer player, Vec3 base)
    {
        EntityDimensions dimensions = player.getDimensions(player.getPose());
        for(int yOffset = 4; yOffset >= -3; yOffset--)
        {
            Vec3 candidate = new Vec3(base.x, base.y + yOffset, base.z);
            AABB box = dimensions.makeBoundingBox(candidate);
            if(player.level().noCollision(player, box))
            {
                return candidate;
            }
        }
        return null;
    }

    private void spawnPortal(ServerLevel level, Vec3 pos, float yaw)
    {
        Object portal = createPortal(level);
        if(portal == null)
        {
            return;
        }
        moveEntity(portal, pos.x, pos.y, pos.z, yaw, 0.0F);
        addFreshEntity(level, portal);
    }

    private Object createPortal(ServerLevel level)
    {
        try
        {
            Class<?> portalClass = Class.forName(NIGHTMARE_PORTAL_CLASS);
            Object entityType = resolveEntityType(NIGHTMARE_PORTAL_ID).orElse(null);
            if(entityType == null)
            {
                return null;
            }
            return portalClass
                    .getConstructor(net.minecraft.world.entity.EntityType.class, net.minecraft.world.level.Level.class)
                    .newInstance(entityType, level);
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
            return null;
        }
    }

    private void applyExitHit(ServerLevel level, ServerPlayer player, Vec3 pos)
    {
        AABB area = new AABB(pos, pos).inflate(damageRadius, damageRadius, damageRadius);
        for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player))
        {
            target.hurt(player.damageSources().playerAttack(player), damage.floatValue());
        }
    }

    @Override
    public AntarchyNightmarePortalAbility copy()
    {
        AntarchyNightmarePortalAbility ability = new AntarchyNightmarePortalAbility();
        copyBridgeFieldsTo(ability);
        ability.distance = this.distance;
        ability.exitBackOffset = this.exitBackOffset;
        ability.exitSideOffset = this.exitSideOffset;
        ability.travelTicks = this.travelTicks;
        ability.damage = this.damage;
        ability.damageRadius = this.damageRadius;
        return ability;
    }
}
