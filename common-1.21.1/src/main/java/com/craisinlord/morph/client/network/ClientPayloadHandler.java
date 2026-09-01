package com.craisinlord.morph.client.network;

import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.common.packet.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.platform.PacketContext;

public class ClientPayloadHandler {

    public static void handlePacketAcquisition(PacketAcquisition msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        // can recieve these before the level exists on join, just drop them
        if (mc.level == null) return;
        
        Entity origin = mc.level.getEntity(msg.originId);
        Entity acquired = mc.level.getEntity(msg.acquiredId);

        if(origin instanceof LivingEntity && acquired instanceof LivingEntity)
        {
            LivingEntity livingAcquired = (LivingEntity)acquired;
            com.craisinlord.morph.client.entity.EntityAcquisition ent = Morph.acquisitionEntityType.create(mc.level);
            if (ent != null) {
                ent.setTargets((LivingEntity)origin, livingAcquired, msg.isMorphAcquisition);
                mc.level.addEntity(ent);
            }
            
            if(livingAcquired != mc.player)
            {
                livingAcquired.remove(Entity.RemovalReason.DISCARDED);
            }
            else
            {
                if (origin instanceof net.minecraft.world.entity.LivingEntity livingOrigin) {
                    livingAcquired.setYRot(livingOrigin.getYRot());
                    livingAcquired.setXRot(livingOrigin.getXRot());
                    livingAcquired.yHeadRot = livingOrigin.yHeadRot;
                    livingAcquired.yBodyRot = livingOrigin.yBodyRot;
                }
            }

            //block the hurt overlay/death rotation
            livingAcquired.setPos(acquired.getX(), acquired.getY(), acquired.getZ());
            livingAcquired.setYRot(acquired.getYRot());
            livingAcquired.setXRot(acquired.getXRot());
            
            livingAcquired.yBodyRotO = livingAcquired.yBodyRot;
            livingAcquired.oAttackAnim = livingAcquired.attackAnim;
            livingAcquired.yHeadRotO = livingAcquired.yHeadRot;
            livingAcquired.yRotO = livingAcquired.getYRot();
            livingAcquired.xRotO = livingAcquired.getXRot();
            livingAcquired.deathTime = 0;
            livingAcquired.hurtTime = 0;
        }
    }

    public static void handlePacketInvalidateClientHealth(PacketInvalidateClientHealth msg, PacketContext context) {
        // Minecraft.getInstance().player.hasValidHealth = false;
    }

    public static void handlePacketUpdateMorph(PacketUpdateMorph msg, PacketContext context) {
        MorphVariant variant = MorphVariant.createFromNBT(msg.nbt);
        Morph.clientEventHandler.updateMorph(variant);
    }

    public static void handlePacketUpdateBiomassValue(PacketUpdateBiomassValue msg, PacketContext context) {
        Morph.clientEventHandler.getMorphData().biomass = msg.value;
        Morph.clientEventHandler.updateBiomassHud();
    }

    public static void handlePacketUpdateBiomassUpgrades(PacketUpdateBiomassUpgrades msg, PacketContext context) {
        Morph.clientEventHandler.getMorphData().upgrades = msg.upgrades;
        Morph.clientEventHandler.updateBiomassHud();
    }

    public static void handlePacketPlayerData(PacketPlayerData msg, PacketContext context) {
        PlayerMorphData playerMorphData = new PlayerMorphData();
        playerMorphData.read(msg.nbt);
        Morph.clientEventHandler.setPlayerMorphData(playerMorphData);
    }

    public static void handlePacketOpenGenerator(PacketOpenGenerator msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        if(msg.targetId >= 0)
        {
            Entity target = mc.level.getEntity(msg.targetId);

            if(target instanceof LivingEntity && !(target instanceof Player))
            {
                LivingEntity living = (LivingEntity)target;

                mc.setScreen(new com.craisinlord.morph.client.gui.nbt.WorkspaceNbt(mc.screen, living));
            }
        }
        else
        {
            mc.setScreen(new com.craisinlord.morph.client.gui.mob.WorkspaceMobData(mc.screen));
        }
    }

    public static void handlePacketMorphInfo(PacketMorphInfo msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(msg.entId);
        if(entity instanceof Player && !entity.isRemoved())
        {
            MorphHandler.INSTANCE.getMorphInfo((Player)entity).read(msg.nbt);
        }
    }

    public static void handlePacketTriggerAnimation(PacketTriggerAnimation msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(msg.playerId);
        if(entity instanceof Player player && !entity.isRemoved())
        {
            var info = MorphHandler.INSTANCE.getMorphInfo(player);
            if(info.isMorphed())
            {
                LivingEntity livingInstance = info.nextState.getEntityInstance(mc.level, player);
                com.craisinlord.morph.client.render.GeckoLibCompat.triggerAnimation(livingInstance, msg.controllerName, msg.animName);
            }
        }
    }

}
