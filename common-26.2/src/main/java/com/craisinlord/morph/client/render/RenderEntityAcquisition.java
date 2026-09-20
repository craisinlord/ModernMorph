package com.craisinlord.morph.client.render;

import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.client.renderer.state.SimpleEntityReferenceState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderEntityAcquisition extends EntityRenderer<EntityAcquisition, SimpleEntityReferenceState<EntityAcquisition>>
{
    public RenderEntityAcquisition(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public SimpleEntityReferenceState<EntityAcquisition> createRenderState()
    {
        return new SimpleEntityReferenceState<>();
    }

    @Override
    public void extractRenderState(EntityAcquisition acquisition, SimpleEntityReferenceState<EntityAcquisition> state, float partialTicks)
    {
        super.extractRenderState(acquisition, state, partialTicks);
        state.entity = acquisition;
    }

    @Override
    public void submit(SimpleEntityReferenceState<EntityAcquisition> state, com.mojang.blaze3d.vertex.PoseStack stack, SubmitNodeCollector submitter, CameraRenderState cameraRenderState)
    {
        super.submit(state, stack, submitter, cameraRenderState);
    }

    @Override
    public boolean shouldRender(EntityAcquisition entity, Frustum camera, double camX, double camY, double camZ)
    {
        entity.syncWithOriginPosition();
        return super.shouldRender(entity, camera, camX, camY, camZ);
    }

    public static class RenderFactory implements EntityRendererProvider<EntityAcquisition>
    {
        @Override
        public EntityRenderer<EntityAcquisition, ?> create(EntityRendererProvider.Context context)
        {
            return new RenderEntityAcquisition(context);
        }
    }
}
