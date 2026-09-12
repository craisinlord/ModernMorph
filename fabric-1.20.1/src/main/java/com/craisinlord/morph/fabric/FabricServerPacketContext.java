package com.craisinlord.morph.fabric;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class FabricServerPacketContext implements PacketContext
{
    private final ServerPlayer player;

    public FabricServerPacketContext(ServerPlayer player)
    {
        this.player = player;
    }

    @Override
    public boolean isClientbound()
    {
        return false;
    }

    @Override
    public boolean isServerbound()
    {
        return true;
    }

    @Override
    public void enqueueWork(Runnable task)
    {
        player.getServer().execute(task);
    }

    @Override
    public Player player()
    {
        return player;
    }
}
