package com.craisinlord.morph.fabric;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.NetworkTransport;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class FabricNetworkTransport implements NetworkTransport
{
    private static volatile MinecraftServer currentServer;

    public FabricNetworkTransport()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
    }

    @Override
    public void registerChannel(PacketChannel channel)
    {
        ServerPlayNetworking.registerGlobalReceiver(channel.getChannelId(), (server, player, handler, buf, responseSender) -> {
            AbstractPacket packet = channel.decode(buf);
            server.execute(() -> packet.process(new FabricServerPacketContext(player)));
        });

        if(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            registerClientReceiver(channel);
        }
    }

    private void registerClientReceiver(PacketChannel channel)
    {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(channel.getChannelId(), (client, handler, buf, responseSender) -> {
            AbstractPacket packet = channel.decode(buf);
            client.execute(() -> packet.process(new FabricClientPacketContext(client)));
        });
    }

    @Override
    public void sendToServer(PacketChannel channel, AbstractPacket packet)
    {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(channel.getChannelId(), encode(channel, packet));
    }

    @Override
    public void sendToPlayer(PacketChannel channel, AbstractPacket packet, ServerPlayer player)
    {
        ServerPlayNetworking.send(player, channel.getChannelId(), encode(channel, packet));
    }

    @Override
    public void sendToTracking(PacketChannel channel, AbstractPacket packet, Entity entity)
    {
        for(ServerPlayer tracking : PlayerLookup.tracking(entity))
        {
            sendToPlayer(channel, packet, tracking);
        }
        if(entity instanceof ServerPlayer self && !PlayerLookup.tracking(entity).contains(self))
        {
            sendToPlayer(channel, packet, self);
        }
    }

    @Override
    public void sendToAll(PacketChannel channel, AbstractPacket packet)
    {
        if(currentServer == null) return;
        for(ServerPlayer player : PlayerLookup.all(currentServer))
        {
            sendToPlayer(channel, packet, player);
        }
    }

    @Override
    public void sendToAllExcept(PacketChannel channel, AbstractPacket packet, ServerPlayer except)
    {
        if(currentServer == null) return;
        for(ServerPlayer player : PlayerLookup.all(currentServer))
        {
            if(player != except)
            {
                sendToPlayer(channel, packet, player);
            }
        }
    }

    private FriendlyByteBuf encode(PacketChannel channel, AbstractPacket packet)
    {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        channel.encode(packet, buf);
        return buf;
    }
}
