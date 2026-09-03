package com.craisinlord.morph.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.HumanoidArm;
import com.craisinlord.morph.ichunutil.client.model.TabulaModelRenderer;

public class HandInfoImpl implements HandHandler.HandInfo {
    public Class<? extends EntityModel> modelClass;
    public String forClass;
    public String[] parts;

    public HandInfoImpl() {}

    @Override
    public TabulaModelRenderer[] getHandParts(HumanoidArm arm, EntityModel model) {
        return new TabulaModelRenderer[0];
    }

    @Override
    public PoseStack[] getPlacementCorrectors(HumanoidArm arm) {
        return new PoseStack[0];
    }

    @Override
    public boolean setup() {
        if(modelClass != null) {
            return true;
        }
        if(forClass == null || forClass.isEmpty()) {
            return false;
        }

        try {
            Class<?> clz = Class.forName(forClass);
            if(EntityModel.class.isAssignableFrom(clz)) {
                modelClass = (Class<? extends EntityModel>)clz;
                return true;
            }
        }
        catch(ClassNotFoundException ignored) {
        }
        return false;
    }

    @Override
    public Class<? extends EntityModel> getModelClass() {
        return modelClass;
    }
}
