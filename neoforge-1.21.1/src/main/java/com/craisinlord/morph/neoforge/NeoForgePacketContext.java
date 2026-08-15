package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class NeoForgePacketContext implements PacketContext
{
    private final IPayloadContext delegate;

    public NeoForgePacketContext(IPayloadContext delegate)
    {
        this.delegate = delegate;
    }

    @Override
    public boolean isClientbound()
    {
        return delegate.flow().isClientbound();
    }

    @Override
    public boolean isServerbound()
    {
        return delegate.flow().isServerbound();
    }

    @Override
    public void enqueueWork(Runnable task)
    {
        delegate.enqueueWork(task);
    }

    @Override
    public Player player()
    {
        return delegate.player();
    }
}
