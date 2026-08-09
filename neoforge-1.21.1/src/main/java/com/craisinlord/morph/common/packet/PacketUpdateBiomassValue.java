package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.common.Morph;
import net.minecraft.network.FriendlyByteBuf;

public class PacketUpdateBiomassValue extends AbstractPacket
{
    public double value;

    public PacketUpdateBiomassValue(){}

    public PacketUpdateBiomassValue(double value)
    {
        this.value = value;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeDouble(value);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        value = buf.readDouble();
    }

    @Override
    public void process(net.neoforged.neoforge.network.handling.IPayloadContext context)
    {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketUpdateBiomassValue(this, context));
        }
    }
}
