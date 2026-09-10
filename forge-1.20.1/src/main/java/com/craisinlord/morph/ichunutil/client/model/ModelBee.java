package com.craisinlord.morph.ichunutil.client.model;
import net.minecraft.client.model.Model;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
public class ModelBee extends Model {
    public static final ResourceLocation TEX_BEE = new ResourceLocation("ichunutil", "textures/model/bee.png");
    public ModelBee() { super(net.minecraft.client.renderer.RenderType::entityCutoutNoCull); }
    @Override
    public void renderToBuffer(PoseStack p, VertexConsumer v, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {}
}

