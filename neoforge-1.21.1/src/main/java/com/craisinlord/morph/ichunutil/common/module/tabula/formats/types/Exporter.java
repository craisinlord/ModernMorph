package com.craisinlord.morph.ichunutil.common.module.tabula.formats.types;

import com.craisinlord.morph.ichunutil.client.gui.bns.Workspace;
import com.craisinlord.morph.ichunutil.common.module.tabula.project.Project;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class Exporter
{
    public final String name;

    public Exporter(String name)
    {
        this.name = name;
    }

    public abstract String getId();

    public abstract boolean export(Project project, Object...params);

    @OnlyIn(Dist.CLIENT)
    public boolean override(Workspace workspace, Project project)
    {
        return false;
    }
}
