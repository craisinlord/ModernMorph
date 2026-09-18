package com.craisinlord.morph.ichunutil.client.tracker.render;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.craisinlord.morph.ichunutil.client.tracker.entity.EntityTracker;
public class RenderTracker extends EntityRenderer<EntityTracker, EntityRenderState> {
    public RenderTracker(EntityRendererProvider.Context ctx) { super(ctx); }
    @Override public EntityRenderState createRenderState() { return new EntityRenderState(); }
    public static class RenderFactory implements EntityRendererProvider<EntityTracker> {
        @Override public EntityRenderer<EntityTracker, ?> create(EntityRendererProvider.Context ctx) { return new RenderTracker(ctx); }
    }
}
