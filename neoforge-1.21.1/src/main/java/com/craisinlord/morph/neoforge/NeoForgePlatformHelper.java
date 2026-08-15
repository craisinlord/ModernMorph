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

    private static boolean hasSubscribeEventMethods(Object listener) {
        for (java.lang.reflect.Method method : listener.getClass().getMethods()) {
            if (method.isAnnotationPresent(net.neoforged.bus.api.SubscribeEvent.class)) {
                return true;
            }
        }
        return false;
    }
}
