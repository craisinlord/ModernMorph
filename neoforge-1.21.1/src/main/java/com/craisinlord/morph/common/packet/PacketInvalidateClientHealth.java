package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import net.minecraft.network.FriendlyByteBuf;

public class PacketInvalidateClientHealth extends AbstractPacket
{
    public PacketInvalidateClientHealth(){}

    @Override
    public void writeTo(FriendlyByteBuf buf){}

    @Override
    public void readFrom(FriendlyByteBuf buf){}

    @Override
    public void process(net.neoforged.neoforge.network.handling.IPayloadContext context)
    {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketInvalidateClientHealth(this, context));
        }
    }
}
