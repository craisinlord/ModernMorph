package com.craisinlord.morph.client.hud;

import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class HudHandler
{
    public HudHandler(Minecraft minecraft, PlayerMorphData morphData)
    {
    }

    public void onClientTick()
    {
    }

    public void onWorldUnload()
    {
    }

    public void destroy()
    {
    }

    public void updateMorphs()
    {
    }

    public void updateBiomass(PlayerMorphData morphData)
    {
    }

    public void onHudRender(float partialTick)
    {
    }

    public void drawBiomassBar(GuiGraphics guiGraphics, int x, int y, float partialTick, float alpha)
    {
    }

    public boolean onRawMouseButton(int button, int action)
    {
        return false;
    }

    public boolean onMouseScroll(double scrollDelta)
    {
        return false;
    }

    public void handleInput(KeyBind keyBind, boolean isReleased)
    {
    }
}
