package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.common.Morph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class PacketUpdateMorph extends AbstractPacket //Only used for the full list of variants. Singular morphs should not use this!
{
    public CompoundTag nbt;

    public PacketUpdateMorph(){}

    public PacketUpdateMorph(CompoundTag nbt)
    {
        this.nbt = nbt;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeNbt(nbt);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        nbt = buf.readNbt();
    }

    @Override
    public void process(net.neoforged.neoforge.network.handling.IPayloadContext context)
    {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketUpdateMorph(this, context));
        }
    }
}
