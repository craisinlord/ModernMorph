package com.craisinlord.morph.forge;

import com.craisinlord.morph.platform.PacketContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class ForgePacketContext implements PacketContext
{
    private final NetworkEvent.Context delegate;

    public ForgePacketContext(NetworkEvent.Context delegate)
    {
        this.delegate = delegate;
    }

    @Override
    public boolean isClientbound()
    {
        return delegate.getDirection() == NetworkDirection.PLAY_TO_CLIENT;
    }

    @Override
    public boolean isServerbound()
    {
        return delegate.getDirection() == NetworkDirection.PLAY_TO_SERVER;
    }

    @Override
    public void enqueueWork(Runnable task)
    {
        delegate.enqueueWork(task);
    }

    @Override
    public Player player()
    {
        if(isServerbound())
        {
            return delegate.getSender();
        }
        return Minecraft.getInstance().player;
    }
}

