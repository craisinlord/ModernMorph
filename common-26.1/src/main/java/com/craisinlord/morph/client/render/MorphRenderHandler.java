package com.craisinlord.morph.client.render;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.api.morph.MorphState;
import com.craisinlord.morph.client.entity.CaptureSupport;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class MorphRenderHandler
{
    private MorphRenderHandler()
    {
    }

    private static float playerShadowSize = -1F;
    private static boolean changedShadowSize = false;

    public static CaptureSupport.ModelPartCapture currentCapture = null;

    public static boolean isRenderingMorph = false;
    public static boolean denyRenderNameplate = false;

    public static void renderMorphInfo(Player player, MorphInfoImpl info, PoseStack stack, MultiBufferSource buffer, int light, float partialTick)
    {
        isRenderingMorph = true;

        float morphProgress = info.getMorphProgress(partialTick);
        if(morphProgress < 1F)
        {
            float skinProg = 1F;
            float transitionProgress = info.getTransitionProgressSine(partialTick);
            renderTransitionState(player, info, stack, buffer, light, 0, partialTick, transitionProgress, skinProg);
        }
        else
        {
            LivingEntity entInstance = info.nextState.getEntityInstance(player.level(), player);
            renderLiving(info.nextState, entInstance, stack, buffer, light, partialTick);
        }

        isRenderingMorph = false;
    }

    private static void renderLiving(MorphState state, LivingEntity living, PoseStack stack, MultiBufferSource buffer, int light, float partialTick)
    {
        renderLiving(state, living, stack, buffer, light, partialTick, false);
    }

    private static void renderLiving(MorphState state, LivingEntity living, PoseStack stack, MultiBufferSource buffer, int light, float partialTick, boolean forceDuringInvisibility)
    {
        EntityRenderer<? super LivingEntity, ?> livingRenderer = net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
        if(livingRenderer != null)
        {
            renderLiving(livingRenderer, living, stack, buffer, light, partialTick, forceDuringInvisibility);
            if (living instanceof Mob && living.isBaby())
            {
                state.renderedShadowSize = MorphRenderHelper.getShadowRadius(livingRenderer) * 0.5F;
            }
            else
            {
                state.renderedShadowSize = MorphRenderHelper.getShadowRadius(livingRenderer);
            }
        }
    }

    public static void renderLiving(EntityRenderer<? super LivingEntity, ?> renderer, LivingEntity living, PoseStack stack, MultiBufferSource buffer, int light, float partialTick, boolean forceDuringInvisibility)
    {
        boolean isInvisible = living.isInvisible();
        if(forceDuringInvisibility && isInvisible)
        {
            living.setInvisible(false);
        }
        renderLiving(renderer, living, stack, buffer, light, partialTick);
        if(forceDuringInvisibility && isInvisible)
        {
            living.setInvisible(true);
        }
    }

    public static void renderLiving(EntityRenderer<? super LivingEntity, ?> renderer, LivingEntity living, PoseStack stack, MultiBufferSource buffer, int light, float partialTick)
    {
    }

    public static void renderTransitionState(Player player, MorphInfoImpl info, PoseStack stack, MultiBufferSource buffer, int light, int overlay, float partialTick, float transitionProgress, float skinAlpha)
    {
        MorphTransitionState transitionState;
        if(info.transitionState instanceof MorphTransitionState existing)
        {
            transitionState = existing;
        }
        else
        {
            transitionState = new MorphTransitionState();
            info.transitionState = transitionState;
        }
        transitionState.renderTransitionState(player, info, stack, buffer, light, overlay, partialTick, transitionProgress, skinAlpha);
    }

    public static void restoreShadowSize(EntityRenderer<?, ?> renderer)
    {
        if(playerShadowSize == -1F)
        {
            playerShadowSize = MorphRenderHelper.getShadowRadius(renderer);
        }

        if(changedShadowSize)
        {
            changedShadowSize = false;
            MorphRenderHelper.setShadowRadius(renderer, playerShadowSize);
        }
    }

    public static void setShadowSize(EntityRenderer<?, ?> renderer, MorphInfo info, float partialTick)
    {
        float morphProgress = info.getMorphProgress(partialTick);
        if(morphProgress < 1F)
        {
            float prevSize = info.prevState.renderedShadowSize;
            float nextSize = info.nextState.renderedShadowSize;
            MorphRenderHelper.setShadowRadius(renderer, prevSize + (nextSize - prevSize) * info.getTransitionProgressSine(partialTick));
        }
        else
        {
            MorphRenderHelper.setShadowRadius(renderer, info.nextState.renderedShadowSize);
        }

        changedShadowSize = true;
    }

    public static class MorphTransitionState
    {
        public void renderTransitionState(Player player, MorphInfo info, PoseStack stack, MultiBufferSource buffer, int light, int overlay, float partialTick, float transitionProgress, float skinAlpha)
        {
        }
    }
}
