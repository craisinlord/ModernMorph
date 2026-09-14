package com.craisinlord.morph.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.Morph;

public class ModelAcquisition
{
    public void render(EntityAcquisition entity, float partialTick, PoseStack stack, VertexConsumer buffer, int light, int overlay)
    {
        if(!entity.livingOrigin.isInvisible() || Morph.configServer.biomassSkinWhilstInvisible)
        {
            for(EntityAcquisition.Tendril tendril : entity.tendrils)
            {
                if(!tendril.isDone())
                {
                    tendril.renderTendril(entity, stack, buffer, light, overlay, partialTick);
                    tendril.renderCapture(entity, stack, buffer, light, overlay, partialTick);
                }
            }
        }
        else
        {
            for(EntityAcquisition.Tendril tendril : entity.tendrils)
            {
                if(!tendril.isDone())
                {
                    tendril.renderCapture(entity, stack, buffer, light, overlay, partialTick);
                }
            }
        }
    }
}
