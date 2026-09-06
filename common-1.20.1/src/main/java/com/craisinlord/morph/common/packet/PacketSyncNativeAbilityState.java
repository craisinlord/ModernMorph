package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PacketSyncNativeAbilityState extends AbstractPacket
{
    public int playerId;
    public List<Op> ops = new ArrayList<>();

    public PacketSyncNativeAbilityState() {}

    public PacketSyncNativeAbilityState(int playerId, Op... ops)
    {
        this.playerId = playerId;
        this.ops = Arrays.asList(ops);
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeVarInt(playerId);
        buf.writeVarInt(ops.size());
        for(Op op : ops)
        {
            buf.writeBoolean(op.isField);
            buf.writeUtf(op.name);
            buf.writeByte(op.type.ordinal());
            switch(op.type)
            {
                case BOOLEAN -> buf.writeBoolean((Boolean)op.value);
                case INT -> buf.writeVarInt((Integer)op.value);
                case VEC3 ->
                {
                    Vec3 vec = (Vec3)op.value;
                    buf.writeDouble(vec.x);
                    buf.writeDouble(vec.y);
                    buf.writeDouble(vec.z);
                }
                case NULL -> {}
            }
        }
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        playerId = buf.readVarInt();
        int count = buf.readVarInt();
        List<Op> read = new ArrayList<>(count);
        for(int i = 0; i < count; i++)
        {
            boolean isField = buf.readBoolean();
            String name = readString(buf);
            ValueType type = ValueType.values()[buf.readByte()];
            Object value = switch(type)
            {
                case BOOLEAN -> buf.readBoolean();
                case INT -> buf.readVarInt();
                case VEC3 -> new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
                case NULL -> null;
            };
            read.add(new Op(isField, name, type, value));
        }
        ops = read;
    }

    @Override
    public void process(PacketContext context)
    {
        if(context.isClientbound())
        {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketSyncNativeAbilityState(this, context));
        }
    }

    public enum ValueType { BOOLEAN, INT, VEC3, NULL }

    public static class Op
    {
        public final boolean isField;
        public final String name;
        public final ValueType type;
        public final Object value;

        private Op(boolean isField, String name, ValueType type, Object value)
        {
            this.isField = isField;
            this.name = name;
            this.type = type;
            this.value = value;
        }

        public static Op method(String name, boolean value) { return new Op(false, name, ValueType.BOOLEAN, value); }
        public static Op method(String name, int value) { return new Op(false, name, ValueType.INT, value); }
        public static Op method(String name, Vec3 value) { return value == null ? new Op(false, name, ValueType.NULL, null) : new Op(false, name, ValueType.VEC3, value); }
        public static Op field(String name, boolean value) { return new Op(true, name, ValueType.BOOLEAN, value); }
        public static Op field(String name, int value) { return new Op(true, name, ValueType.INT, value); }
        public static Op field(String name, Vec3 value) { return value == null ? new Op(true, name, ValueType.NULL, null) : new Op(true, name, ValueType.VEC3, value); }
    }
}
