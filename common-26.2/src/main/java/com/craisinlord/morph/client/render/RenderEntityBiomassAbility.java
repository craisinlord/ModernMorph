package com.craisinlord.morph.client.render;

import com.craisinlord.morph.client.entity.EntityBiomassAbility;
import com.craisinlord.morph.client.renderer.state.SimpleEntityReferenceState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class RenderEntityBiomassAbility extends EntityRenderer<EntityBiomassAbility, SimpleEntityReferenceState<EntityBiomassAbility>>
{
    public RenderEntityBiomassAbility(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public SimpleEntityReferenceState<EntityBiomassAbility> createRenderState()
    {
        return new SimpleEntityReferenceState<>();
    }

    @Override
    public void extractRenderState(EntityBiomassAbility ability, SimpleEntityReferenceState<EntityBiomassAbility> state, float partialTick)
    {
        super.extractRenderState(ability, state, partialTick);
        state.entity = ability;
    }

    @Override
    public void submit(SimpleEntityReferenceState<EntityBiomassAbility> state, com.mojang.blaze3d.vertex.PoseStack stack, SubmitNodeCollector submitter, CameraRenderState cameraRenderState)
    {
        super.submit(state, stack, submitter, cameraRenderState);
    }

    @Override
    public boolean shouldRender(EntityBiomassAbility ability, Frustum camera, double camX, double camY, double camZ)
    {
        ability.syncWithOriginPosition();
        return super.shouldRender(ability, camera, camX, camY, camZ);
    }

    public static class RenderFactory implements EntityRendererProvider<EntityBiomassAbility>
    {
        @Override
        public EntityRenderer<EntityBiomassAbility, ?> create(EntityRendererProvider.Context context)
        {
            return new RenderEntityBiomassAbility(context);
        }
    }
}
