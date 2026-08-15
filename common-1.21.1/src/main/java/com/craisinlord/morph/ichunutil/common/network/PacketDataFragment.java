package com.craisinlord.morph.ichunutil.common.network;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.network.FriendlyByteBuf;

import java.util.EnumMap;
import java.util.HashMap;

/**
 * Generic data fragment class. Used by child mods to send files larger than 32kb to the server or vice versa.
 * Handling to be done by the mod class.
 */
public abstract class PacketDataFragment extends AbstractPacket
{
    public String fileName;
    public short packetTotal;
    public short packetNumber;
    public byte[] data;

    public PacketDataFragment() {}

    public PacketDataFragment(String fileName, int packetTotal, int packetNumber, byte[] data)
    {
        this.fileName = fileName;
        this.packetTotal = (short)packetTotal;
        this.packetNumber = (short)packetNumber;
        this.data = data;
    }

    @Override
    public void writeTo(FriendlyByteBuf buffer)
    {
        buffer.writeUtf(fileName);
        buffer.writeShort(packetTotal);
        buffer.writeShort(packetNumber);
        buffer.writeInt(data.length);
        buffer.writeBytes(data);
    }

    @Override
    public void readFrom(FriendlyByteBuf buffer)
    {
        fileName = buffer.readUtf(32767);
        packetTotal = buffer.readShort();
        packetNumber = buffer.readShort();

        data = new byte[buffer.readInt()];

        buffer.readBytes(data);
    }

    public enum Side { CLIENT, SERVER }

    public byte[] process(Side side) //returns null if not complete, data if complete.
    {
        HashMap<String, byte[][]> sidedFiles = SIDED_PARTIAL_DATA.computeIfAbsent(side, v -> new HashMap<>());
        byte[][] packets = sidedFiles.computeIfAbsent(fileName, v -> new byte[packetTotal][]);
        packets[packetNumber] = data;

        boolean complete = true;
        for(byte[] b : packets)
        {
            if(b == null || b.length == 0)
            {
                complete = false;
                break;
            }
        }
        if(complete)
        {
            int size = 0;
            for(int i = 0; i < packets.length; i++)
            {
                size += packets[i].length;
            }
            byte[] fileData = new byte[size];

            int index = 0;
            for(int i = 0; i < packets.length; i++)
            {
                System.arraycopy(packets[i], 0, fileData, index, packets[i].length);
                index += packets[i].length;
            }

            sidedFiles.remove(fileName);

            return fileData;
        }
        return null;
    }

    @Override
    public void process(PacketContext context)
    {
        Side side = context.isServerbound() ? Side.SERVER : Side.CLIENT;
        context.enqueueWork(() -> process(side));
    }

    public static final EnumMap<Side, HashMap<String, byte[][]>> SIDED_PARTIAL_DATA = new EnumMap<>(Side.class);
}
