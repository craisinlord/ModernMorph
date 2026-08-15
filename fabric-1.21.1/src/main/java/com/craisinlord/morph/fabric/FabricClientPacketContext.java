package com.craisinlord.morph.fabric;

import com.craisinlord.morph.platform.PacketContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.entity.player.Player;

public class FabricClientPacketContext implements PacketContext
{
    private final ClientPlayNetworking.Context delegate;

    public FabricClientPacketContext(ClientPlayNetworking.Context delegate)
    {
        this.delegate = delegate;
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
        delegate.client().execute(task);
    }

    @Override
    public Player player()
    {
        return delegate.player();
    }
}
