package com.craisinlord.morph.platform;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

import java.nio.file.Path;
import java.util.Collection;

public interface PlatformHelper {

    static PlatformHelper getInstance() {
        return PlatformHelperImpl.INSTANCE;
    }

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    boolean isClient();

    boolean isServer();

    String getModVersion();

    Path getConfigDir();

    void registerDynamicListener(Object listener);

    void unregisterDynamicListener(Object listener);

    NetworkTransport getNetworkTransport();

    ServerPlayer createFakePlayer(ServerLevel level, GameProfile profile);

    CompoundTag getPersistentData(Entity entity);

    MorphInfo getMorphInfo(Player player);

    void setDropCapture(LivingEntity entity, Collection<ItemEntity> dropCapture);
}
