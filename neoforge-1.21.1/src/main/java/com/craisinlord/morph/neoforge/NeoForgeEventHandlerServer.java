package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.common.core.ServerEventHandlerImpl;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

public class NeoForgeEventHandlerServer extends ServerEventHandlerImpl
{
    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinLevelEvent event)
    {
        if(shouldCancelEntityJoin(event.getEntity()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingAttacked(LivingIncomingDamageEvent event)
    {
        if(shouldCancelDamage(event.getSource().getDirectEntity(), event.getEntity()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event)
    {
        if(onLivingDeath(event.getEntity(), event.getSource()))
        {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityDimensions(net.neoforged.neoforge.event.entity.EntityEvent.Size event)
    {
        EntityDimensions morphed = getMorphedDimensions(event.getEntity());
        if(morphed != null)
        {
            event.setNewSize(morphed);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event)
    {
        if(event.getEntity() instanceof ServerPlayer serverPlayer)
        {
            onPlayerTick(serverPlayer);
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event)
    {
        onPlayerLogin((ServerPlayer)event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event)
    {
        onPlayerClone(event.getEntity(), event.getOriginal());
    }

    @SubscribeEvent
    public void onWorldLoad(LevelEvent.Load event)
    {
        if(!event.getLevel().isClientSide() && event.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel)
        {
            onWorldLoad(serverLevel);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event)
    {
        registerCommands(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) //do this early so we do it before the server loads our Level save.
    {
        onServerAboutToStart();
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event)
    {
        onServerStopped();
    }
}
