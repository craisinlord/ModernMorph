package com.craisinlord.morph.fabric;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.packet.PacketAbility;
import com.craisinlord.morph.common.packet.PacketMorphInput;
import com.craisinlord.morph.common.packet.PacketRequestMorphInfo;
import com.craisinlord.morph.common.packet.PacketSessionSync;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class MorphFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Morph.acquisitionAnimationSender = (originId, acquiredId, isMorphAcquisition, trackingAnchor) ->
                Constants.LOGGER.warn("Acquisition animation packet not yet implemented on Fabric (PacketAcquisition still depends on the NeoForge-only ConfigClient/EntityTypes)");

        Morph.syncPacketSender = new Morph.SyncPacketSender()
        {
            @Override
            public void sendUpdateMorph(net.minecraft.nbt.CompoundTag variantNbt, net.minecraft.server.level.ServerPlayer player)
            {
                Constants.LOGGER.warn("sendUpdateMorph not yet implemented on Fabric");
            }

            @Override
            public void sendMorphInfoToTracking(int entityId, net.minecraft.nbt.CompoundTag infoNbt, net.minecraft.world.entity.LivingEntity trackingAnchor)
            {
                Constants.LOGGER.warn("sendMorphInfoToTracking not yet implemented on Fabric");
            }

            @Override
            public void sendMorphInfoTo(int entityId, net.minecraft.nbt.CompoundTag infoNbt, net.minecraft.server.level.ServerPlayer target)
            {
                Constants.LOGGER.warn("sendMorphInfoTo not yet implemented on Fabric");
            }

            @Override
            public void sendUpdateBiomassValue(double biomass, net.minecraft.server.level.ServerPlayer player)
            {
                Constants.LOGGER.warn("sendUpdateBiomassValue not yet implemented on Fabric");
            }
        };

        Morph.init();

        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT,
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph"),
                SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph")));

        MorphApi.setApiImpl(MorphHandler.INSTANCE);

        Morph.channel = new PacketChannel(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph_info"), "2",
                PacketRequestMorphInfo.class,
                PacketSessionSync.class,
                PacketMorphInput.class,
                PacketAbility.class
        );
        Morph.channel.register();
    }
}
