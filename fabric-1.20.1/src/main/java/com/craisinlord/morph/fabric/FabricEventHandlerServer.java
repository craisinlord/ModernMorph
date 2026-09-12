package com.craisinlord.morph.fabric;

import com.craisinlord.morph.common.core.ServerEventHandlerImpl;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

public class FabricEventHandlerServer extends ServerEventHandlerImpl
{
    public void register()
    {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !shouldCancelDamage(source.getDirectEntity(), entity));
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !onLivingDeath(entity, source));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for(ServerPlayer player : server.getPlayerList().getPlayers())
            {
                onPlayerTick(player);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerLogin(handler.player));

        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> onPlayerClone(newPlayer, oldPlayer));

        ServerWorldEvents.LOAD.register((server, level) -> onWorldLoad(level));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));

        ServerLifecycleEvents.SERVER_STARTING.register(server -> onServerAboutToStart());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStopped());
    }
}
