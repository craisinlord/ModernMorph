package com.craisinlord.morph.ichunutil.common.network;

import com.craisinlord.morph.platform.PlatformHelper;
import it.unimi.dsi.fastutil.objects.Object2ByteOpenHashMap;
import com.craisinlord.morph.ichunutil.common.iChunUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class PacketChannel
{
    private final ResourceLocation channelId;
    private final Object2ByteOpenHashMap<Class<? extends AbstractPacket>> clzToId;
    private final Class<? extends AbstractPacket>[] idToClz;

    @SuppressWarnings("unchecked")
    @SafeVarargs
    public PacketChannel(ResourceLocation name, String protocolVersion, Class<? extends AbstractPacket>... packetTypes)
    {
        this.channelId = name;
        clzToId = new Object2ByteOpenHashMap<>(packetTypes.length);
        for (int i = 0; i < packetTypes.length; i++)
        {
            clzToId.put(packetTypes[i], (byte) i);
        }
        idToClz = packetTypes;
    }

    public ResourceLocation getChannelId()
    {
        return channelId;
    }

    public void register()
    {
        PlatformHelper.getInstance().getNetworkTransport().registerChannel(this);
    }

    public void sendToServer(AbstractPacket packet)
    {
        PlatformHelper.getInstance().getNetworkTransport().sendToServer(this, packet);
    }

    public void sendTo(AbstractPacket packet, ServerPlayer player)
    {
        PlatformHelper.getInstance().getNetworkTransport().sendToPlayer(this, packet, player);
    }

    public void sendToPlayersTrackingEntityAndSelf(AbstractPacket packet, net.minecraft.world.entity.Entity entity)
    {
        PlatformHelper.getInstance().getNetworkTransport().sendToTracking(this, packet, entity);
    }

    public void sendToAll(AbstractPacket packet)
    {
        PlatformHelper.getInstance().getNetworkTransport().sendToAll(this, packet);
    }

    public void sendToAllExcept(AbstractPacket packet, ServerPlayer except)
    {
        PlatformHelper.getInstance().getNetworkTransport().sendToAllExcept(this, packet, except);
    }

    public AbstractPacket decode(FriendlyByteBuf buf)
    {
        byte id = buf.readByte();
        if (id < 0 || id >= idToClz.length) throw new IllegalStateException("Unknown packet id: " + id);
        try
        {
            AbstractPacket pkt = idToClz[id].getDeclaredConstructor().newInstance();
            pkt.readFrom(buf);
            return pkt;
        }
        catch (Exception e)
        {
            iChunUtil.LOGGER.error("Failed to decode packet id {}", id, e);
            throw new RuntimeException(e);
        }
    }

    public void encode(AbstractPacket packet, FriendlyByteBuf buf)
    {
        buf.writeByte(clzToId.getByte(packet.getClass()));
        packet.writeTo(buf);
    }

    public record PacketHolderPayload(ResourceLocation channelId, AbstractPacket inner) implements CustomPacketPayload
    {
        @Override
        public CustomPacketPayload.Type<PacketHolderPayload> type()
        {
            return type(channelId);
        }

        public static CustomPacketPayload.Type<PacketHolderPayload> type(ResourceLocation id)
        {
            return new CustomPacketPayload.Type<>(id);
        }

        public static StreamCodec<FriendlyByteBuf, PacketHolderPayload> codec(PacketChannel channel)
        {
            return StreamCodec.of(
                    (buf, holder) -> channel.encode(holder.inner(), buf),
                    (buf) -> new PacketHolderPayload(channel.channelId, channel.decode(buf))
            );
        }
    }
}
