package com.craisinlord.morph.client;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.client.hud.HudHandler;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.minecraft.client.Minecraft;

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

    public void onClientTick()
    {
        com.craisinlord.morph.ichunutil.client.key.KeyBind.ALL.forEach(com.craisinlord.morph.ichunutil.client.key.KeyBind::tick);
        if(hudHandler != null)
        {
            hudHandler.onClientTick();
        }
    }

    @Override
    public void handleInput(KeyBind keyBind, boolean isReleased)
    {
        if(hudHandler != null)
        {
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

            if(!handled && variant.hasVariants())
            {
                morphs.add(variant);
            }

            Collections.sort(morphData.morphs);
            if(hudHandler != null)
            {
                hudHandler.updateMorphs();
            }
        }
        else
        {
            Constants.LOGGER.error("Received morph data update without client save data: {}", variant.id);
        }
    }

    @Override
    public void setPlayerMorphData(PlayerMorphData playerMorphData)
    {
        morphData = playerMorphData;
        Morph.clientPlayerMorphData = playerMorphData;

        if(morphData == null)
        {
            if(hudHandler != null)
            {
                hudHandler.destroy();
                hudHandler = null;
            }
            return;
        }

        morphData.morphs.removeIf(morph -> !morph.hasVariants());
        Collections.sort(morphData.morphs);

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

    @Override
    public void updateBiomassHud()
    {
        if(hudHandler != null)
        {
            hudHandler.updateBiomass(morphData);
        }
    }
}
