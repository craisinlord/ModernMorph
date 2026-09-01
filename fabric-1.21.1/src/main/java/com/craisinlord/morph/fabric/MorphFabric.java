package com.craisinlord.morph.fabric;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.packet.*;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class MorphFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Morph.init();

        Registry.register(BuiltInRegistries.SOUND_EVENT,
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph"),
                SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph")));

        MorphApi.setApiImpl(MorphHandler.INSTANCE);

        Morph.channel = new PacketChannel(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "morph_info"), "4",
                PacketPlayerData.class,
                PacketRequestMorphInfo.class,
                PacketMorphInfo.class,
                PacketUpdateMorph.class,
                PacketSessionSync.class,
                PacketMorphInput.class,
                PacketAcquisition.class,
                PacketUpdateBiomassValue.class,
                PacketUpdateBiomassUpgrades.class,
                PacketInvalidateClientHealth.class,
                PacketOpenGenerator.class,
                PacketAbility.class,
                PacketTriggerAnimation.class
        );
        Morph.channel.register();

        new FabricEventHandlerServer().register();

        com.craisinlord.morph.common.resource.ResourceHandler.loadResources();
    }
}
