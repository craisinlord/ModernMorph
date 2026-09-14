package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

public class PacketRequestMorphInfo extends AbstractPacket
{
    public UUID playerId;

    public PacketRequestMorphInfo(){}

    public PacketRequestMorphInfo(UUID id)
    {
        playerId = id;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeUUID(playerId);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        playerId = buf.readUUID();
    }

    @Override
    public void process(com.craisinlord.morph.platform.PacketContext context)
    {
        context.enqueueWork(() -> {
            net.minecraft.server.level.ServerPlayer sender = (net.minecraft.server.level.ServerPlayer) context.player();
            Player player = sender.level().getServer().getPlayerList().getPlayer(playerId);
            if(player != null && !player.isRemoved())
            {
                Morph.channel.sendTo(new PacketMorphInfo(player.getId(), MorphHandler.INSTANCE.getMorphInfo(player).write(new CompoundTag())), sender);
            }
        });
    }
}
