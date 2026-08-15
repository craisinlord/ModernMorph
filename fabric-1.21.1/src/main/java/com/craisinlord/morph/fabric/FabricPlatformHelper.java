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
}
