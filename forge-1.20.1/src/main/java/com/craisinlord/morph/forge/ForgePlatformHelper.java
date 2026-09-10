package com.craisinlord.morph.forge;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import com.craisinlord.morph.Constants;
import com.craisinlord.morph.platform.NetworkTransport;
import com.craisinlord.morph.platform.PlatformHelper;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ForgePlatformHelper implements PlatformHelper {

    private static final NetworkTransport NETWORK_TRANSPORT = new ForgeNetworkTransport();
    private static final Map<UUID, com.craisinlord.morph.api.morph.MorphInfo> MORPH_INFOS = new ConcurrentHashMap<>();

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    @Override
    public boolean isServer() {
        return FMLEnvironment.dist.isDedicatedServer();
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
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(listener);
        }
    }

    @Override
    public void unregisterDynamicListener(Object listener) {
        if (hasSubscribeEventMethods(listener)) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listener);
        }
    }

    @Override
    public NetworkTransport getNetworkTransport() {
        return NETWORK_TRANSPORT;
    }

    @Override
    public net.minecraft.server.level.ServerPlayer createFakePlayer(net.minecraft.server.level.ServerLevel level, com.mojang.authlib.GameProfile profile) {
        return new net.minecraftforge.common.util.FakePlayer(level, profile);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getPersistentData(net.minecraft.world.entity.Entity entity) {
        return entity.getPersistentData();
    }

    @Override
    public com.craisinlord.morph.api.morph.MorphInfo getMorphInfo(net.minecraft.world.entity.player.Player player) {
        return MORPH_INFOS.computeIfAbsent(player.getUUID(), uuid -> new com.craisinlord.morph.common.morph.MorphInfoImpl(player));
    }

    @Override
    public void setDropCapture(net.minecraft.world.entity.LivingEntity entity, java.util.Collection<net.minecraft.world.entity.item.ItemEntity> dropCapture) {
        entity.captureDrops(dropCapture);
    }

    private static boolean hasSubscribeEventMethods(Object listener) {
        for (java.lang.reflect.Method method : listener.getClass().getMethods()) {
            if (method.isAnnotationPresent(net.minecraftforge.eventbus.api.SubscribeEvent.class)) {
                return true;
            }
        }
        return false;
    }
}

