package com.craisinlord.morph;

import com.craisinlord.morph.common.config.ConfigServer;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.common.resource.ResourceHandler;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.PlatformHelper;

public final class Morph
{
    public static ConfigServer configServer;
    public static PacketChannel channel;

    public static PlayerMorphData clientPlayerMorphData;

    public interface AcquisitionAnimationSender
    {
        void send(int originId, int acquiredId, boolean isMorphAcquisition, net.minecraft.world.entity.Entity trackingAnchor);
    }

    public static AcquisitionAnimationSender acquisitionAnimationSender;

    public interface SyncPacketSender
    {
        void sendUpdateMorph(net.minecraft.nbt.CompoundTag variantNbt, net.minecraft.server.level.ServerPlayer player);

        void sendMorphInfoToTracking(int entityId, net.minecraft.nbt.CompoundTag infoNbt, net.minecraft.world.entity.LivingEntity trackingAnchor);

        void sendMorphInfoTo(int entityId, net.minecraft.nbt.CompoundTag infoNbt, net.minecraft.server.level.ServerPlayer target);

        void sendUpdateBiomassValue(double biomass, net.minecraft.server.level.ServerPlayer player);
    }

    public static SyncPacketSender syncPacketSender;

    public static void init()
    {
        if(!ResourceHandler.setupEnv())
        {
            Constants.LOGGER.error("Error initialising Morph Resource Handler! Terminating init.");
            return;
        }

        configServer = new ConfigServer().init();

        Constants.LOGGER.info("{} {} initializing on {}", Constants.MOD_NAME,
            PlatformHelper.getInstance().getModVersion(),
            PlatformHelper.getInstance().getPlatformName());
    }

    private Morph()
    {
    }

    public static class Advancements
    {
        public static final net.minecraft.resources.ResourceLocation UNLOCK_BIOMASS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "unlock_biomass");
    }
}
