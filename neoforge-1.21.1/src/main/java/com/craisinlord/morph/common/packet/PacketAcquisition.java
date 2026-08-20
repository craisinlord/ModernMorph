package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.neoforge.MorphNeoForge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.FriendlyByteBuf;

public class PacketAcquisition extends AbstractPacket
{
    public int originId;
    public int acquiredId;

    public boolean isMorphAcquisition;

    public PacketAcquisition(){}

    public PacketAcquisition(int originId, int acquiredId, boolean isMorphAcquisition)
    {
        this.originId = originId;
        this.acquiredId = acquiredId;
        this.isMorphAcquisition = isMorphAcquisition;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeInt(originId);
        buf.writeInt(acquiredId);
        buf.writeBoolean(isMorphAcquisition);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        originId = buf.readInt();
        acquiredId = buf.readInt();
        isMorphAcquisition = buf.readBoolean();
    }

    @Override
    public void process(com.craisinlord.morph.platform.PacketContext context)
    {
        if(isMorphAcquisition && (MorphNeoForge.configClient.acquisitionPlayAnimation == 1 || MorphNeoForge.configClient.acquisitionPlayAnimation == 3)|| !isMorphAcquisition && MorphNeoForge.configClient.acquisitionPlayAnimation >= 2)
        {
            if (context.isClientbound()) {
                context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketAcquisition(this, context));
            }
        }
    }
}
