package com.craisinlord.morph.ichunutil.common.network;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.network.FriendlyByteBuf;

public abstract class AbstractPacket
{
    public abstract void writeTo(FriendlyByteBuf buf);
    public abstract void readFrom(FriendlyByteBuf buf);
    /** Called on the receiver side (may be on networking thread). Enqueue to main thread as needed. */
    public abstract void process(PacketContext context);
    public final String readString(FriendlyByteBuf buf) { return buf.readUtf(32767); }
}
