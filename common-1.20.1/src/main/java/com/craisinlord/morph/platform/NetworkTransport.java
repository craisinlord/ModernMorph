package com.craisinlord.morph.platform;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

// each loader impls this so packet stuff stays seperate from common
public interface NetworkTransport
{
    void registerChannel(PacketChannel channel);

    void sendToServer(PacketChannel channel, AbstractPacket packet);

    void sendToPlayer(PacketChannel channel, AbstractPacket packet, ServerPlayer player);

    void sendToTracking(PacketChannel channel, AbstractPacket packet, Entity entity);

    void sendToAll(PacketChannel channel, AbstractPacket packet);

    void sendToAllExcept(PacketChannel channel, AbstractPacket packet, ServerPlayer except);
}
