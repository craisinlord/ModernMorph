package com.craisinlord.morph.client.gui.biomass.window.element;

import com.craisinlord.morph.ichunutil.client.gui.bns.window.view.element.Element;
import com.craisinlord.morph.ichunutil.common.entity.util.EntityHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import java.util.ArrayList;

public class ElementRipple extends Element<ElementBiomassUpgrades>
{
    public int age;

    public ElementRipple(@Nonnull ElementBiomassUpgrades parent)
    {
        super(parent);
    }

    @Override
    public void tick()
    {
        age++;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        float prog = 10F * Mth.clamp((age + partialTick) / 20F, 0F, 1F);
        double dist = ElementUpgradeNode.SIZE * 3.5D;
        if(prog < 1F)
        {
            return;
        }

        float alpha = 1F - EntityHelper.sineifyProgress(Mth.clamp((age - 10 + partialTick) / 10F, 0F, 1F));
        double travDist = dist * Math.log10(prog);
        int radius = Math.max(1, (int)Math.round(travDist));
        int colour = ((int)(alpha * 255F) << 24) | 0x00FFFFFF;
        guiGraphics.renderOutline(getLeft() - radius, getTop() - radius, radius * 2, radius * 2, colour);

        float nextProg = 10F * Mth.clamp((age + 1 + partialTick) / 20F, 0F, 1F);
        double nextTravDist = dist * Math.log10(nextProg);

        Vec3 ourVec = getAsVector();
        ArrayList<ElementUpgradeNode> activeNodes = parentFragment.getActiveNodes();
        for(ElementUpgradeNode node : activeNodes)
        {
            double nodeDist = ourVec.distanceTo(node.getAsVector());
            if(nodeDist < dist && nodeDist < nextTravDist && nodeDist > travDist && nodeDist > ElementUpgradeNode.SIZE)
            {
                Vec3 diff = getAsVector().subtract(node.getAsVector());
                Vec3 normal = diff.normalize();
                double mag = (dist - nodeDist) / dist * 0.5D;
                Vec3 mul = normal.multiply(mag, mag, mag);
                node.pushX -= mul.x;
                node.pushY -= mul.y;
            }
        }
    }

    public Vec3 getAsVector()
    {
        return new Vec3(posX, posY, 0D);
    }

    @Override
    public int getLeft()
    {
        return super.getLeft() + parentFragment.offsetX;
    }

    @Override
    public int getRight()
    {
        return super.getRight() + parentFragment.offsetX;
    }

    @Override
    public int getTop()
    {
        return super.getTop() + parentFragment.offsetY;
    }

    @Override
    public int getBottom()
    {
        return super.getBottom() + parentFragment.offsetY;
    }
}
