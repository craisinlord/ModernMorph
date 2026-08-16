package com.craisinlord.morph.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import com.craisinlord.morph.Constants;
import com.craisinlord.morph.platform.NetworkTransport;
import com.craisinlord.morph.platform.PlatformHelper;

import java.nio.file.Path;

public class FabricPlatformHelper implements PlatformHelper {

    private static final NetworkTransport NETWORK_TRANSPORT = new FabricNetworkTransport();

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean isServer() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    }

    @Override
    public String getModVersion() {
        return FabricLoader.getInstance()
            .getModContainer(Constants.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("unknown");
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void registerDynamicListener(Object listener) {
    }

    @Override
    public void unregisterDynamicListener(Object listener) {
    }

    @Override
    public NetworkTransport getNetworkTransport() {
        return NETWORK_TRANSPORT;
    }

    @Override
    public net.minecraft.server.level.ServerPlayer createFakePlayer(net.minecraft.server.level.ServerLevel level, com.mojang.authlib.GameProfile profile) {
        return new FabricFakePlayer(level, profile);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getPersistentData(net.minecraft.world.entity.Entity entity) {
        return ((PersistentDataHolder) entity).morph$getPersistentData();
    }

    @Override
    public void setDropCapture(net.minecraft.world.entity.LivingEntity entity, java.util.Collection<net.minecraft.world.entity.item.ItemEntity> dropCapture) {
        ((PersistentDataHolder) entity).morph$setDropCapture(dropCapture);
    }

    @Override
    public com.craisinlord.morph.api.morph.MorphInfo getMorphInfo(net.minecraft.world.entity.player.Player player) {
        throw new UnsupportedOperationException("MorphInfo storage isn't wired up on Fabric yet - MorphInfoImpl needs to move to common first (Phase 6/7 of the migration)");
    }
}
