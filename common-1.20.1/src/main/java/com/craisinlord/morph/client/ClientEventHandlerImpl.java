package com.craisinlord.morph.client;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.client.hud.HudHandler;
import com.craisinlord.morph.client.render.MorphRenderHandler;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.common.packet.PacketRequestMorphInfo;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;

public class ClientEventHandlerImpl implements Morph.ClientEventHandler
{
    public PlayerMorphData morphData;
    public HudHandler hudHandler;

    @Override
    public PlayerMorphData getMorphData()
    {
        return morphData;
    }

    @Override
    public HudHandler getHudHandler()
    {
        return hudHandler;
    }

    public boolean onRenderPlayerPre(Player player, PlayerRenderer renderer, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTick)
    {
        if(MorphRenderHandler.isRenderingMorph) //we're rendering a player morph, forgetaboutit
        {
            return false;
        }

        //Disables the render of this player if this player is riding the render view entity and the game is in first person
        if(Morph.configClient.morphDisableRidingPlayerRenderInFirstPerson && player.getVehicle() == Minecraft.getInstance().cameraEntity && Minecraft.getInstance().options.getCameraType().equals(CameraType.FIRST_PERSON))
        {
            return true;
        }

        MorphRenderHandler.restoreShadowSize(renderer);

        if(!player.isRemoved())
        {
            MorphInfoImpl info = (MorphInfoImpl)MorphHandler.INSTANCE.getMorphInfo(player);
            if(!info.requested)
            {
                Morph.channel.sendToServer(new PacketRequestMorphInfo(player.getGameProfile().getId()));
                info.requested = true;
            }
            else if(info.isMorphed())
            {
                MorphRenderHandler.renderMorphInfo(player, info, poseStack, bufferSource, packedLight, partialTick);
                MorphRenderHandler.setShadowSize(renderer, info, partialTick);
                return true;
            }
        }
        return false;
    }

    public boolean onRenderNameTag(Entity entity)
    {
        return false;
    }

    public void onClientPlayerTick(Player player)
    {
        if(!player.isRemoved())
        {
            MorphHandler.INSTANCE.getMorphInfo(player).tick();

            if(player == Minecraft.getInstance().player && player.tickCount == 10)
            {
                MorphInfo info = MorphHandler.INSTANCE.getMorphInfo(player);
                if(!info.requested)
                {
                    Morph.channel.sendToServer(new PacketRequestMorphInfo(player.getGameProfile().getId()));
                    info.requested = true;
                }
            }
        }
    }

    @Override
    public void handleInput(KeyBind keyBind, boolean isReleased)
    {
        if (hudHandler != null) {
            hudHandler.handleInput(keyBind, isReleased);
        }
    }

    @Override
    public void updateMorph(MorphVariant variant)
    {
        if(morphData != null)
        {
            boolean handled = false;

            ArrayList<MorphVariant> morphs = morphData.morphs;
            for(int i = 0; i < morphs.size(); i++)
            {
                MorphVariant morph = morphs.get(i);
                if(morph.id.equals(variant.id))
                {
                    morphs.remove(i);
                    if(variant.hasVariants())
                    {
                        morphs.add(i, variant);
                    }
                    handled = true;
                    break;
                }
            }

            if(!handled && variant.hasVariants()) //presume a new morph
            {
                morphs.add(variant);
            }

            hudHandler.updateMorphs();

            Collections.sort(morphData.morphs); //sort in order of name.
        }
        else
        {
            Constants.LOGGER.error("We got morph data but we don't have the save data! Variant: {}", variant.id);
        }
    }

    @Override
    public void setPlayerMorphData(PlayerMorphData playerMorphData)
    {
        morphData = playerMorphData;
        Morph.clientPlayerMorphData = playerMorphData;

        if(morphData == null) //disconnected, do cleanup
        {
            if(hudHandler != null)
            {
                hudHandler.destroy();
                hudHandler = null;
            }
        }
        else
        {
            morphData.morphs.removeIf(morph -> !morph.hasVariants()); //we remove those that don't have variants, don't care no more

            Collections.sort(morphData.morphs); //sort in order of name.

            if(hudHandler == null)
            {
                hudHandler = new HudHandler(Minecraft.getInstance(), morphData);
            }
            else
            {
                hudHandler.updateBiomass(morphData);
                hudHandler.updateMorphs();
            }
        }
    }

    @Override
    public void updateBiomassHud()
    {
        if(hudHandler != null)
        {
            hudHandler.updateBiomass(morphData);
        }
    }
}
