package com.craisinlord.morph.ichunutil.client.gui.bns.window.view.element;

import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.craisinlord.morph.ichunutil.client.gui.bns.window.Fragment;
import com.craisinlord.morph.ichunutil.client.render.RenderHelper;
import net.minecraft.resources.Identifier;

import javax.annotation.Nonnull;

public class ElementTexture extends Element
{
    public Identifier textureLocation;
    public boolean warping;

    public ElementTexture(@Nonnull Fragment parent, Identifier rl)
    {
        super(parent);
        this.textureLocation = rl;
    }

    public ElementTexture setWarping()
    {
        warping = true;
        return this;
    }

    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        bindTexture(textureLocation);

        if(warping)
        {
            RenderHelper.draw(guiGraphics, getLeft() + 2, getTop() + 2, width - 4, height - 4, 0);
        }
        else
        {
            int length = Math.min(width, height) - 4;
            int x = (int)(getLeft() + (width / 2D) - (length / 2D));
            int y = (int)(getTop() + (height / 2D) - (length / 2D));
            RenderHelper.draw(guiGraphics, x , y, length, length, 0);
        }
    }
}
