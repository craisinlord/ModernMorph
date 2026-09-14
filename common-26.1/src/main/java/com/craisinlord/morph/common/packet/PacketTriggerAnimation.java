package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import net.minecraft.network.FriendlyByteBuf;

public class PacketTriggerAnimation extends AbstractPacket
{
    public int playerId;
    public String controllerName;
    public String animName;

    public PacketTriggerAnimation() {}

    public PacketTriggerAnimation(int playerId, String controllerName, String animName)
    {
        this.playerId = playerId;
        this.controllerName = controllerName;
        this.animName = animName;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeVarInt(playerId);
        buf.writeUtf(controllerName);
        buf.writeUtf(animName);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        playerId = buf.readVarInt();
        controllerName = readString(buf);
        animName = readString(buf);
    }

    @Override
    public void process(com.craisinlord.morph.platform.PacketContext context)
    {
        if(context.isClientbound())
        {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketTriggerAnimation(this, context));
        }
    }
}
