package com.craisinlord.morph.forge;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.NetworkTransport;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;

public class ForgeNetworkTransport implements NetworkTransport
{
    private static final Map<PacketChannel, SimpleChannel> CHANNELS = new HashMap<>();

    @Override
    public void registerChannel(PacketChannel channel)
    {
        SimpleChannel simpleChannel = NetworkRegistry.newSimpleChannel(
                channel.getChannelId(),
                () -> "4",
                "4"::equals,
                "4"::equals
        );
        simpleChannel.registerMessage(
                0,
                AbstractPacket.class,
                (packet, buf) -> channel.encode(packet, buf),
                channel::decode,
                (packet, contextSupplier) -> {
                    ForgePacketContext context = new ForgePacketContext(contextSupplier.get());
                    packet.process(context);
                    contextSupplier.get().setPacketHandled(true);
                }
        );
        CHANNELS.put(channel, simpleChannel);
    }

    @Override
    public void sendToServer(PacketChannel channel, AbstractPacket packet)
    {
        get(channel).sendToServer(packet);
    }

    @Override
    public void sendToPlayer(PacketChannel channel, AbstractPacket packet, ServerPlayer player)
    {
        get(channel).send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public void sendToTracking(PacketChannel channel, AbstractPacket packet, Entity entity)
    {
        get(channel).send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
    }

    @Override
    public void sendToAll(PacketChannel channel, AbstractPacket packet)
    {
        get(channel).send(PacketDistributor.ALL.noArg(), packet);
    }

    @Override
    public void sendToAllExcept(PacketChannel channel, AbstractPacket packet, ServerPlayer except)
    {
        if (ServerLifecycleHooks.getCurrentServer() != null)
        {
            for (ServerPlayer sp : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers())
            {
                if (sp != except) sendToPlayer(channel, packet, sp);
            }
        }
    }

    private static SimpleChannel get(PacketChannel channel)
    {
        SimpleChannel simpleChannel = CHANNELS.get(channel);
        if(simpleChannel == null)
        {
            throw new IllegalStateException("Packet channel has not been registered: " + channel.getChannelId());
        }
        return simpleChannel;
    }
}

