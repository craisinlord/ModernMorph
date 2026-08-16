package com.craisinlord.morph.fabric;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.CommonListenerCookie;

public class FabricFakePlayer extends ServerPlayer
{
    public FabricFakePlayer(ServerLevel level, GameProfile profile)
    {
        super(level.getServer(), level, profile, ClientInformation.createDefault());

        Connection connection = new Connection(PacketFlow.SERVERBOUND)
        {
            @Override
            public void send(Packet<?> packet, PacketSendListener listener) {}

            @Override
            public void tick() {}
        };
        this.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, this, CommonListenerCookie.createInitial(profile, false));
    }

    @Override
    public boolean isSpectator()
    {
        return false;
    }

    @Override
    public boolean isCreative()
    {
        return false;
    }
}
