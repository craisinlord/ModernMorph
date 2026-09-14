package com.craisinlord.morph.ichunutil.client.model.tabula;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.craisinlord.morph.ichunutil.client.model.TabulaModelRenderer;
import com.craisinlord.morph.ichunutil.client.model.util.ModelHelper;
import com.craisinlord.morph.ichunutil.common.module.tabula.project.Project;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ModelTabula extends Model<Object>
{
    public final Project project;
    public final List<TabulaModelRenderer> models = new ArrayList<>();
    public boolean isDirty = true;

    public ModelTabula(Project project)
    {
        super(new ModelPart(List.of(), new HashMap<>()), id -> null);
        this.project = project;
    }

    public void createParts()
    {
        models.clear();
        project.parts.forEach(part -> {
            TabulaModelRenderer renderer = ModelHelper.createModelPart(part, true);
            models.add(renderer);
        });
    }

    @Override
    public void setupAnim(Object state)
    {
        if(isDirty)
        {
            isDirty = false;
            createParts();
        }
    }
}
