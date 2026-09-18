package com.craisinlord.morph.ichunutil.client.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;

public class ModelBee extends Model<Object> {
    public static final Identifier TEX_BEE = Identifier.fromNamespaceAndPath("ichunutil", "textures/model/bee.png");

    public ModelBee() {
        super(new ModelPart(List.of(), new HashMap<>()), id -> null);
    }

    @Override
    public void setupAnim(Object state) {
    }
}
