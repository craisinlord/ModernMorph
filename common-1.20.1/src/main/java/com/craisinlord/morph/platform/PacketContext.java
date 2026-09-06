package com.craisinlord.morph.platform;

import net.minecraft.world.entity.player.Player;

public interface PacketContext
{
    boolean isClientbound();

    boolean isServerbound();

    void enqueueWork(Runnable task);

    Player player();
}
