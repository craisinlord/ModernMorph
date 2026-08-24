package com.craisinlord.morph.common.core;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.biomass.BiomassUpgradeHandler;
import com.craisinlord.morph.common.command.CommandMorph;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.morph.save.MorphSavedData;
import com.craisinlord.morph.common.packet.PacketPlayerData;
import com.craisinlord.morph.common.packet.PacketSessionSync;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class ServerEventHandlerImpl
{
    // ghost = the fake mob we keep for the morph's stats, it should never actually spawn
    public boolean shouldCancelEntityJoin(Entity entity)
    {
        return MorphHandler.INSTANCE.isMorphGhost(entity);
    }

    public boolean shouldCancelDamage(Entity directAttacker, LivingEntity hurt)
    {
        return MorphHandler.INSTANCE.isMorphGhost(directAttacker) || MorphHandler.INSTANCE.isMorphGhost(hurt);
    }

    public boolean onLivingDeath(LivingEntity entity, DamageSource source)
    {
        if(MorphHandler.INSTANCE.isMorphGhost(entity))
        {
            return true;
        }

        if(!entity.level().isClientSide && source.getEntity() instanceof ServerPlayer killer && !killer.isRemoved() && entity.getId() > 0)
        {
            MorphHandler.INSTANCE.handleMurderEvent(killer, entity);
        }
        return false;
    }

    public EntityDimensions getMorphedDimensions(Entity entity)
    {
        if(entity instanceof Player player && !entity.isRemoved() && entity.getId() > 0 && entity.tickCount >= 0)
        {
            MorphInfo info = MorphHandler.INSTANCE.getMorphInfo(player);
            if(info.isMorphed())
            {
                return info.getMorphSize(1F);
            }
        }
        return null;
    }

    public void onPlayerTick(ServerPlayer player)
    {
        if(!player.isRemoved())
        {
            MorphHandler.INSTANCE.getMorphInfo(player).tick();
        }
    }

    public void onPlayerLogin(ServerPlayer player)
    {
        if(!(player.getServer().isSingleplayer() && player.getGameProfile().getName().equals(player.getServer().getSingleplayerProfile().getName()))) //if the player is not the client in singleplayer
        {
            Morph.channel.sendTo(new PacketSessionSync(BiomassUpgradeHandler.BIOMASS_UPGRADES.values()), player);
        }
        Morph.channel.sendTo(new PacketPlayerData(MorphHandler.INSTANCE.getPlayerMorphData(player).write(new CompoundTag())), player);
    }

    public void onPlayerClone(Player newPlayer, Player oldPlayer)
    {
        MorphHandler.INSTANCE.getMorphInfo(newPlayer).read(MorphHandler.INSTANCE.getMorphInfo(oldPlayer).write(new CompoundTag()));
    }

    public void onWorldLoad(ServerLevel level)
    {
        if(level.dimension().equals(Level.OVERWORLD))
        {
            MorphHandler.INSTANCE.setSaveData(level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MorphSavedData::new, MorphSavedData::load, null), MorphSavedData.ID));
        }
    }

    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        CommandMorph.register(dispatcher);
    }

    public void onServerAboutToStart()
    {
        BiomassUpgradeHandler.loadBiomassUpgrades();
    }

    public void onServerStopped()
    {
        MorphHandler.INSTANCE.setSaveData(null);
    }
}
