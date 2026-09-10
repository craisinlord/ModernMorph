package com.craisinlord.morph.forge;

import com.craisinlord.morph.common.core.ServerEventHandlerImpl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

public class ForgeEventHandlerServer extends ServerEventHandlerImpl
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
    public void onLivingAttacked(LivingHurtEvent event)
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
    public void onPlayerTick(PlayerTickEvent event)
    {
        if(event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer serverPlayer)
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

