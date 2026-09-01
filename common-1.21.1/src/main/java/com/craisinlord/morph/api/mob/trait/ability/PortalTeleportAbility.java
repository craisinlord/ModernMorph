package com.craisinlord.morph.api.mob.trait.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class PortalTeleportAbility extends Ability<PortalTeleportAbility>
{
    public String portalEntityId;
    public Double distance;
    public Integer cooldown;
    public String animControllerName;
    public String enterAnimName;
    public String exitAnimName;
    public String soundEventId;

    public PortalTeleportAbility()
    {
        type = "abilityPortalTeleport";
    }

    @Override
    public void addHooks()
    {
        if(distance == null) distance = 24.0;
        if(cooldown == null) cooldown = 300;
        super.addHooks();
    }

    @Override
    public void tick(float strength)
    {
    }

    @Override
    public void onAction(boolean isDown)
    {
        if(!isDown || !(player instanceof ServerPlayer) || !(player.level() instanceof ServerLevel serverLevel)
                || player.getCooldowns().isOnCooldown(Items.ENDER_EYE))
        {
            return;
        }

        Vec3 entryPos = player.position();

        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getViewVector(1.0F);
        Vec3 targetVec = eyePos.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);
        ClipContext context = new ClipContext(eyePos, targetVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        HitResult hitResult = player.level().clip(context);

        double targetX = hitResult.getLocation().x;
        double targetY = hitResult.getLocation().y;
        double targetZ = hitResult.getLocation().z;
        if(hitResult.getType() == HitResult.Type.BLOCK)
        {
            BlockHitResult blockHit = (BlockHitResult)hitResult;
            BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            targetX = pos.getX() + 0.5;
            targetY = pos.getY();
            targetZ = pos.getZ() + 0.5;
        }

        spawnPortalVisual(serverLevel, entryPos);
        if(enterAnimName != null)
        {
            triggerAnimation(animControllerName == null ? "special_controller" : animControllerName, enterAnimName);
        }

        boolean success = player.randomTeleport(targetX, targetY, targetZ, true);
        if(success)
        {
            spawnPortalVisual(serverLevel, player.position());
            if(exitAnimName != null)
            {
                triggerAnimation(animControllerName == null ? "special_controller" : animControllerName, exitAnimName);
            }

            SoundEvent sound = soundEventId != null
                    ? BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(soundEventId)).orElse(null)
                    : null;
            if(sound == null)
            {
                sound = SoundEvents.ENDERMAN_TELEPORT;
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);

            player.getCooldowns().addCooldown(Items.ENDER_EYE, cooldown);
        }
    }

    private void spawnPortalVisual(ServerLevel serverLevel, Vec3 pos)
    {
        if(portalEntityId == null)
        {
            return;
        }
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(portalEntityId)).orElse(null);
        if(entityType == null)
        {
            return;
        }
        Entity portal = entityType.create(serverLevel);
        if(portal == null)
        {
            return;
        }
        portal.setPos(pos.x, pos.y, pos.z);
        serverLevel.addFreshEntity(portal);
    }

    @Override
    public PortalTeleportAbility copy()
    {
        PortalTeleportAbility ability = new PortalTeleportAbility();
        ability.portalEntityId = this.portalEntityId;
        ability.distance = this.distance;
        ability.cooldown = this.cooldown;
        ability.animControllerName = this.animControllerName;
        ability.enterAnimName = this.enterAnimName;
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
