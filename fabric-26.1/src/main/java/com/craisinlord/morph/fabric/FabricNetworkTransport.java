package com.craisinlord.morph.fabric;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.NetworkTransport;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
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
        CustomPacketPayload.Type<PacketChannel.PacketHolderPayload> type = PacketChannel.PacketHolderPayload.type(channel.getChannelId());
        var codec = PacketChannel.PacketHolderPayload.codec(channel);

        registerPayloadType(type, codec, "serverboundPlay", "playC2S");
        registerPayloadType(type, codec, "clientboundPlay", "playS2C");

        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                context.player().level().getServer().execute(() -> payload.inner().process(new FabricServerPacketContext(context))));

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            registerClientReceiver(type);
        }
    }

    private void registerClientReceiver(CustomPacketPayload.Type<PacketChannel.PacketHolderPayload> type)
    {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                context.client().execute(() -> payload.inner().process(new FabricClientPacketContext(context))));
    }

    private static void registerPayloadType(CustomPacketPayload.Type<PacketChannel.PacketHolderPayload> type, Object codec, String... factoryMethods)
    {
        try
        {
            Class<?> registryClass = Class.forName("net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry");
            ReflectiveOperationException lastError = null;
            for (String factoryMethod : factoryMethods)
            {
                try
                {
                    Object registry = registryClass.getMethod(factoryMethod).invoke(null);
                    registry.getClass().getMethod("register", CustomPacketPayload.Type.class, net.minecraft.network.codec.StreamCodec.class)
                            .invoke(registry, type, codec);
                    return;
                }
                catch(ReflectiveOperationException e)
                {
                    lastError = e;
                }
            }
            throw new IllegalStateException("Unable to register Fabric payload type via " + String.join(", ", factoryMethods), lastError);
        }
        catch(ReflectiveOperationException e)
        {
            throw new IllegalStateException("Unable to resolve Fabric payload registry", e);
        }
    }

    @Override
    public void sendToServer(PacketChannel channel, AbstractPacket packet)
    {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToPlayer(PacketChannel channel, AbstractPacket packet, ServerPlayer player)
    {
        ServerPlayNetworking.send(player, new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToTracking(PacketChannel channel, AbstractPacket packet, Entity entity)
    {
        PacketChannel.PacketHolderPayload payload = new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet);
        for (ServerPlayer tracking : PlayerLookup.tracking(entity))
        {
            ServerPlayNetworking.send(tracking, payload);
        }
        if (entity instanceof ServerPlayer self && !PlayerLookup.tracking(entity).contains(self))
        {
            ServerPlayNetworking.send(self, payload);
        }
    }

    @Override
    public void sendToAll(PacketChannel channel, AbstractPacket packet)
    {
        if (currentServer == null) return;
        PacketChannel.PacketHolderPayload payload = new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet);
        for (ServerPlayer player : PlayerLookup.all(currentServer))
        {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @Override
    public void sendToAllExcept(PacketChannel channel, AbstractPacket packet, ServerPlayer except)
    {
        if (currentServer == null) return;
        PacketChannel.PacketHolderPayload payload = new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet);
        for (ServerPlayer player : PlayerLookup.all(currentServer))
        {
            if (player != except) ServerPlayNetworking.send(player, payload);
        }
    }
}
