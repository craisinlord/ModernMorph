package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.NetworkTransport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class NeoForgeNetworkTransport implements NetworkTransport
{
    private static IEventBus modEventBus;

    public static void setModEventBus(IEventBus bus)
    {
        modEventBus = bus;
    }

    @Override
    public void registerChannel(PacketChannel channel)
    {
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar(channel.getChannelId().getNamespace());
            registrar.playBidirectional(
                    PacketChannel.PacketHolderPayload.type(channel.getChannelId()),
                    PacketChannel.PacketHolderPayload.codec(channel),
                    (payload, context) -> payload.inner().process(new NeoForgePacketContext(context)),
                    (payload, context) -> payload.inner().process(new NeoForgePacketContext(context))
            );
        });
    }

    @Override
    public void sendToServer(PacketChannel channel, AbstractPacket packet)
    {
        ClientPacketDistributor.sendToServer(new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToPlayer(PacketChannel channel, AbstractPacket packet, ServerPlayer player)
    {
        PacketDistributor.sendToPlayer(player, new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToTracking(PacketChannel channel, AbstractPacket packet, Entity entity)
    {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToAll(PacketChannel channel, AbstractPacket packet)
    {
        PacketDistributor.sendToAllPlayers(new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
    }

    @Override
    public void sendToAllExcept(PacketChannel channel, AbstractPacket packet, ServerPlayer except)
    {
        if (ServerLifecycleHooks.getCurrentServer() != null)
        {
            for (ServerPlayer sp : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers())
            {
                if (sp != except) PacketDistributor.sendToPlayer(sp, new PacketChannel.PacketHolderPayload(channel.getChannelId(), packet));
            }
        }
    }
}
