package com.craisinlord.morph.ichunutil.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Collection;

public class RenderHelper {
    public static Collection<RenderTarget> frameBuffers = new ArrayList<>();

    public static void startGlScissor(int x, int y, int w, int h) {
    }

    public static void endGlScissor() {
    }

    // --- Draw methods used by GUI element classes ---

    public static void draw(Object guiGraphics, double x, double y, double w, double h, double z) {
        draw(guiGraphics, x, y, w, h, z, 0D, 0D, 1D, 1D);
    }

    // Track the last bound texture for use in draw() calls
    private static Identifier lastBoundTexture = null;

    public static void setLastBoundTexture(Identifier rl) {
        lastBoundTexture = rl;
    }

    public static void draw(Object guiGraphics, double x, double y, double w, double h, double z, double u, double v, double uw, double vh) {
    }

    public static void startDrawBatch() {
    }

    public static void drawBatch(Object guiGraphics, double x, double y, double w, double h, double z, double u, double v, double uw, double vh) {
        draw(guiGraphics, x, y, w, h, z, u, v, uw, vh);
    }

    public static void endDrawBatch() {
    }

    // --- Colour drawing ---

    public static void drawColour(Object guiGraphics, int colour, int alpha, double x, double y, double w, double h, double z) {
    }

    public static void drawColour(Object guiGraphics, int r, int g, int b, int a, double x, double y, double w, double h, double z) {
    }

    // --- Texture drawing ---

    public static void drawTexture(Object guiGraphics, Identifier loc, double x, double y, double w, double h, double z) {
    }

    public static void drawTexture(Object guiGraphics, Identifier loc, double x, double y, double w, double h, double z, double u, double v, double uw, double vh) {
    }

    // --- Framebuffer management ---

    public static RenderTarget createFrameBuffer() {
        return null;
    }

    public static void deleteFrameBuffer(RenderTarget buffer) {
        if(buffer == null)
        {
            return;
        }
        buffer.destroyBuffers();
        frameBuffers.remove(buffer);
    }

    // --- Pose interpolation ---

    public static PoseStack.Pose createInterimStackEntry(PoseStack.Pose prev, PoseStack.Pose next, float prog) {
        Matrix4f prevP = prev.pose();
        Matrix4f nextP = next.pose();
        Matrix3f prevN = prev.normal();
        Matrix3f nextN = next.normal();

        Matrix4f destP = new Matrix4f(prevP).lerp(nextP, prog);
        Matrix3f destN = new Matrix3f(prevN).lerp(nextN, prog);

        PoseStack.Pose created = new PoseStack.Pose();
        created.pose().set(destP);
        created.normal().set(destN);
        return created;
    }
}
