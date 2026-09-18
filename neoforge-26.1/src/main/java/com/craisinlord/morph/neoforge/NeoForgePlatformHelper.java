package com.craisinlord.morph.neoforge;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import com.craisinlord.morph.Constants;
import com.craisinlord.morph.platform.NetworkTransport;
import com.craisinlord.morph.platform.PlatformHelper;

import java.nio.file.Path;

public class NeoForgePlatformHelper implements PlatformHelper {

    private static final NetworkTransport NETWORK_TRANSPORT = new NeoForgeNetworkTransport();

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.getDist().isClient();
    }

    @Override
    public boolean isServer() {
        return FMLEnvironment.getDist().isDedicatedServer();
    }

    @Override
    public String getModVersion() {
        return ModList.get().getModFileById(Constants.MOD_ID).versionString();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void registerDynamicListener(Object listener) {
        if (hasSubscribeEventMethods(listener)) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(listener);
        }
    }

    @Override
    public void unregisterDynamicListener(Object listener) {
        if (hasSubscribeEventMethods(listener)) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);
        }
    }

    @Override
    public NetworkTransport getNetworkTransport() {
        return NETWORK_TRANSPORT;
    }

    @Override
    public net.minecraft.server.level.ServerPlayer createFakePlayer(net.minecraft.server.level.ServerLevel level, com.mojang.authlib.GameProfile profile) {
        return new net.neoforged.neoforge.common.util.FakePlayer(level, profile);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getPersistentData(net.minecraft.world.entity.Entity entity) {
        return entity.getPersistentData();
    }

    @Override
    public com.craisinlord.morph.api.morph.MorphInfo getMorphInfo(net.minecraft.world.entity.player.Player player) {
        return player.getData(MorphAttachments.MORPH_INFO);
    }

    @Override
    public void setDropCapture(net.minecraft.world.entity.LivingEntity entity, java.util.Collection<net.minecraft.world.entity.item.ItemEntity> dropCapture) {
        entity.captureDrops(dropCapture);
    }

    private static boolean hasSubscribeEventMethods(Object listener) {
        for (java.lang.reflect.Method method : listener.getClass().getMethods()) {
            if (method.isAnnotationPresent(net.neoforged.bus.api.SubscribeEvent.class)) {
                return true;
            }
        }
        return false;
    }
}
