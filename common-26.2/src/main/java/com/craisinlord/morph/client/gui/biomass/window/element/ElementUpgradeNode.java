package com.craisinlord.morph.client.gui.biomass.window.element;

import com.craisinlord.morph.api.biomass.BiomassUpgrade;
import com.craisinlord.morph.api.biomass.BiomassUpgradeInfo;
import com.craisinlord.morph.ichunutil.client.gui.bns.window.view.element.Element;
import com.craisinlord.morph.ichunutil.client.gui.bns.window.view.element.ElementToggleTextured;
import com.craisinlord.morph.ichunutil.common.entity.util.EntityHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Random;
import java.util.function.Consumer;

public class ElementUpgradeNode extends ElementToggleTextured<ElementUpgradeNode>
{
    public static int SIZE = 16;
    public static int TOLERANCE_MIN = 2 * SIZE;
    public static int TOLERANCE_MAX = 4 * SIZE;

    private final ElementBiomassUpgrades parent;
    public ElementUpgradeNode parentNode;
    public ArrayList<ElementUpgradeNode> childNodes = new ArrayList<>();
    public int showTime;
    public double lastX;
    public double lastY;
    public double pushX;
    public double pushY;

    @Nonnull
    public BiomassUpgradeInfo upgradeInfo;

    @Nullable
    public BiomassUpgrade actualUpgrade;

    public ElementUpgradeNode(@Nonnull ElementBiomassUpgrades parent, BiomassUpgradeInfo upgradeInfo, BiomassUpgrade actualUpgrade, Consumer<ElementUpgradeNode> callback)
    {
        super(parent, "", upgradeInfo.getTextureLocation(), callback);
        this.parent = parent;
        this.showTime = -1;
        setWarping();
        this.upgradeInfo = upgradeInfo;
        this.actualUpgrade = actualUpgrade;
    }

    public void setParentNode(ElementUpgradeNode parent)
    {
        this.parentNode = parent;
        parent.childNodes.add(this);
    }

    public void allocateChildPlacements(Random rand)
    {
        for(ElementUpgradeNode childNode : childNodes)
        {
            rand.setSeed(Math.abs(childNode.upgradeInfo.id.hashCode() + net.minecraft.client.Minecraft.getInstance().getUser().getProfileId().hashCode()) * 42069L);
            childNode.setPos(posX + rand.nextInt(SIZE * 4), posY + rand.nextInt(SIZE * 4));
            childNode.allocateChildPlacements(rand);
        }
    }

    @Override
    public Element<?> setPos(int x, int y)
    {
        lastX = x;
        lastY = y;
        return super.setPos(x, y);
    }

    @Override
    public void tick()
    {
        if(parentNode != null)
        {
            lastX += pushX;
            lastY += pushY;
            pushX *= 0.98F;
            pushY *= 0.98F;

            if(Math.abs(pushX) < 0.001D)
            {
                pushX = 0D;
            }
            if(Math.abs(pushY) < 0.001D)
            {
                pushY = 0D;
            }

            posX = (int)Math.round(lastX);
            posY = (int)Math.round(lastY);
        }

        if(shouldShow())
        {
            showTime++;
            if(parentNode != null)
            {
                pushAwayFromOthers();
            }
        }
    }

    public void pushAwayFromOthers()
    {
        ArrayList<ElementUpgradeNode> activeNodes = parent.getActiveNodes();
        for(ElementUpgradeNode node : activeNodes)
        {
            if(node == this)
            {
                continue;
            }

            Vec3 diff = getAsVector().subtract(node.getAsVector());
            if(diff.equals(Vec3.ZERO))
            {
                diff = new Vec3(parent.rand.nextGaussian() * 3D, parent.rand.nextGaussian() * 3D, 0D);
            }
            double dist = diff.length();
            if(dist < TOLERANCE_MIN)
            {
                Vec3 normal = diff.normalize();
                double mag = (TOLERANCE_MIN - dist) / TOLERANCE_MIN * 0.1D;
                Vec3 mul = normal.multiply(mag, mag, mag);
                pushX += mul.x;
                pushY += mul.y;
            }
            else if(node == parentNode && dist > TOLERANCE_MAX)
            {
                Vec3 normal = diff.normalize();
                double mag = (TOLERANCE_MAX - dist) / TOLERANCE_MAX * 0.1D;
                Vec3 mul = normal.multiply(mag, mag, mag);
                pushX += mul.x;
                pushY += mul.y;
            }
        }
    }

    public Vec3 getAsVector()
    {
        return new Vec3(getCenterX(), getCenterY(), 0D);
    }

    public void renderLines(GuiGraphics guiGraphics, float partialTick)
    {
        if(parentNode == null)
        {
            return;
        }

        float prog = EntityHelper.sineifyProgress(Mth.clamp((showTime + partialTick) / 10F, 0F, 1F));
        if(prog <= 0F)
        {
            return;
        }

        int parX = parentNode.getLeft() + parentNode.width / 2;
        int parY = parentNode.getTop() + parentNode.height / 2;
        int curX = getLeft() + width / 2;
        int curY = getTop() + height / 2;
        int endX = (int)(parX + (curX - parX) * prog);
        int endY = (int)(parY + (curY - parY) * prog);

        int minX = Math.min(parX, endX);
        int minY = Math.min(parY, endY);
        int maxX = Math.max(parX, endX);
        int maxY = Math.max(parY, endY);
        guiGraphics.renderOutline(minX, minY, Math.max(1, maxX - minX), Math.max(1, maxY - minY), 0xCCFFFFFF);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        float prog = EntityHelper.sineifyProgress(Mth.clamp((showTime + partialTick) / 10F, 0F, 1F));
        if(prog <= 0F)
        {
            return;
        }

        float curSize = SIZE * prog;
        if(curSize < 4F)
        {
            return;
        }

        int preX = posX;
        int preY = posY;

        posX = (int)(posX + (SIZE - curSize) / 2F);
        posY = (int)(posY + (SIZE - curSize) / 2F);
        width = (int)curSize;
        height = (int)curSize;

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        posX = preX;
        posY = preY;
        width = SIZE;
        height = SIZE;
    }

    public boolean shouldShow()
    {
        return true;
    }

    public boolean isActive()
    {
        return showTime >= 0;
    }

    public int getCenterX()
    {
        return posX + width / 2;
    }

    public int getCenterY()
    {
        return posY + height / 2;
    }

    @Nullable
    @Override
    public String tooltip(double mouseX, double mouseY)
    {
        return upgradeInfo.id;
    }

    @Override
    public int getLeft()
    {
        return super.getLeft() + parent.offsetX;
    }

    @Override
    public int getRight()
    {
        return super.getRight() + parent.offsetX;
    }

    @Override
    public int getTop()
    {
        return super.getTop() + parent.offsetY;
    }

    @Override
    public int getBottom()
    {
        return super.getBottom() + parent.offsetY;
    }

    @Override
    public int getMaxWidth()
    {
        return SIZE;
    }

    @Override
    public int getMaxHeight()
    {
        return SIZE;
    }

    @Override
    public int getMinWidth()
    {
        return SIZE;
    }

    @Override
    public int getMinHeight()
    {
        return SIZE;
    }
}
