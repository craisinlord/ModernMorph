package com.craisinlord.morph.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;

public final class CaptureSupport
{
    private CaptureSupport()
    {
    }

    public static PoseStack.Pose createInterimStackEntry(PoseStack.Pose from, PoseStack.Pose to, float progress)
    {
        Matrix4f pose = new Matrix4f(from.pose()).lerp(to.pose(), progress);
        Matrix3f normal = new Matrix3f(from.normal()).lerp(to.normal(), progress);
        PoseStack.Pose created = new PoseStack.Pose();
        created.pose().set(pose);
        created.normal().set(normal);
        return created;
    }

    public static class ModelPartCapture
    {
        public ArrayList<CaptureInfo> infos = new ArrayList<>();

        public void capture(net.minecraft.client.model.geom.ModelPart part, PoseStack stack)
        {
            infos.add(new CaptureInfo(stack.last().copy()));
        }

        public void render(PoseStack stack, VertexConsumer vertexBuilder, int light, int overlay, float skinAlpha)
        {
        }

        public void render(PoseStack stack, VertexConsumer vertexBuilder, int light, int overlay, float red, float green, float blue, float alpha)
        {
        }
    }

    public static class CaptureInfo
    {
        public final PoseStack.Pose e;

        public CaptureInfo(PoseStack.Pose e)
        {
            this.e = e;
        }

        public void createAndRender(PoseStack stack, VertexConsumer vertexBuilder, int light, int overlay, float red, float green, float blue, float alpha)
        {
        }
    }
}
