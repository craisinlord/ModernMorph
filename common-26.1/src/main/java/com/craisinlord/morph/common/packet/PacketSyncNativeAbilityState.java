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
            buf.writeByte(op.kind.ordinal());
            buf.writeUtf(op.name);
            switch(op.kind)
            {
                case FIELD_VEC3, METHOD_VEC3 ->
                {
                    Vec3 vec = (Vec3)op.value;
                    buf.writeBoolean(vec != null);
                    if(vec != null)
                    {
                        buf.writeDouble(vec.x);
                        buf.writeDouble(vec.y);
                        buf.writeDouble(vec.z);
                    }
                }
                case FIELD_BOOLEAN, METHOD_BOOLEAN -> buf.writeBoolean((Boolean)op.value);
                case FIELD_INT, METHOD_INT, NATIVE_ANIMATION_STATE_START -> buf.writeVarInt((Integer)op.value);
                case METHOD_ENUM ->
                {
                    String[] parts = (String[])op.value;
                    buf.writeUtf(parts[0]);
                    buf.writeUtf(parts[1]);
                }
                case METHOD_NO_ARG, NATIVE_ANIM_FIELD -> {}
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
            Kind kind = Kind.values()[buf.readByte()];
            String name = readString(buf);
            Object value = switch(kind)
            {
                case FIELD_VEC3, METHOD_VEC3 -> buf.readBoolean() ? new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null;
                case FIELD_BOOLEAN, METHOD_BOOLEAN -> buf.readBoolean();
                case FIELD_INT, METHOD_INT, NATIVE_ANIMATION_STATE_START -> buf.readVarInt();
                case METHOD_ENUM -> new String[] { readString(buf), readString(buf) };
                case METHOD_NO_ARG, NATIVE_ANIM_FIELD -> null;
            };
            read.add(new Op(kind, name, value));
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

    public enum Kind
    {
        FIELD_VEC3,
        FIELD_INT,
        FIELD_BOOLEAN,
        METHOD_BOOLEAN,
        METHOD_INT,
        METHOD_VEC3,
        METHOD_NO_ARG,
        METHOD_ENUM,
        NATIVE_ANIM_FIELD,
        NATIVE_ANIMATION_STATE_START
    }

    public static class Op
    {
        public final Kind kind;
        public final String name;
        public final Object value;

        private Op(Kind kind, String name, Object value)
        {
            this.kind = kind;
            this.name = name;
            this.value = value;
        }

        public static Op fieldVec3(String name, Vec3 value) { return new Op(Kind.FIELD_VEC3, name, value); }
        public static Op fieldInt(String name, int value) { return new Op(Kind.FIELD_INT, name, value); }
        public static Op fieldBoolean(String name, boolean value) { return new Op(Kind.FIELD_BOOLEAN, name, value); }
        public static Op methodBoolean(String name, boolean value) { return new Op(Kind.METHOD_BOOLEAN, name, value); }
        public static Op methodInt(String name, int value) { return new Op(Kind.METHOD_INT, name, value); }
        public static Op methodVec3(String name, Vec3 value) { return new Op(Kind.METHOD_VEC3, name, value); }
        public static Op methodNoArg(String name) { return new Op(Kind.METHOD_NO_ARG, name, null); }
        public static Op methodEnum(String name, Enum<?> value) { return new Op(Kind.METHOD_ENUM, name, new String[] { value.getDeclaringClass().getName(), value.name() }); }
        public static Op nativeAnimField(String staticFieldName) { return new Op(Kind.NATIVE_ANIM_FIELD, staticFieldName, null); }
        public static Op nativeAnimationStateStart(String stateName, int tick) { return new Op(Kind.NATIVE_ANIMATION_STATE_START, stateName, tick); }
    }
}
