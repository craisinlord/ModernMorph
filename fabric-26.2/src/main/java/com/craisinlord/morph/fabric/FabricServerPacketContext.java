package com.craisinlord.morph.fabric;

import com.craisinlord.morph.platform.PacketContext;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;

public class FabricServerPacketContext implements PacketContext
{
    private final ServerPlayNetworking.Context delegate;

    public FabricServerPacketContext(ServerPlayNetworking.Context delegate)
    {
        this.delegate = delegate;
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
        delegate.player().level().getServer().execute(task);
    }

    @Override
    public Player player()
    {
        return delegate.player();
    }
}
