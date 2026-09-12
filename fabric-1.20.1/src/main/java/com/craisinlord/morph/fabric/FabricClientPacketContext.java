package com.craisinlord.morph.fabric;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class FabricClientPacketContext implements PacketContext
{
    private final Minecraft client;

    public FabricClientPacketContext(Minecraft client)
    {
        this.client = client;
    }

    @Override
    public boolean isClientbound()
    {
        return true;
    }

    @Override
    public boolean isServerbound()
    {
        return false;
    }

    @Override
    public void enqueueWork(Runnable task)
    {
        client.execute(task);
    }

    @Override
    public Player player()
    {
        return client.player;
    }
}
