package com.craisinlord.morph.ichunutil.client.render;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.craisinlord.morph.ichunutil.common.entity.LatchedEntity;
public class LatchedEntityRenderer<T extends LatchedEntity> extends EntityRenderer<T, EntityRenderState> {
    public LatchedEntityRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @Override public EntityRenderState createRenderState() { return new EntityRenderState(); }
    public static class RenderFactory implements EntityRendererProvider<LatchedEntity> {
        @Override public EntityRenderer<LatchedEntity, ?> create(EntityRendererProvider.Context ctx) { return new LatchedEntityRenderer<>(ctx); }
    }
}
