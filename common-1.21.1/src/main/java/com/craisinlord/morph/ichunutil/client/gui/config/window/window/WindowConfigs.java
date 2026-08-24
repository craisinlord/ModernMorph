package com.craisinlord.morph.ichunutil.client.gui.config.window;

import com.craisinlord.morph.ichunutil.client.gui.bns.window.Window;
import com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs;
import com.craisinlord.morph.ichunutil.client.gui.config.window.view.ViewConfigs;

public class WindowConfigs extends Window<WorkspaceConfigs>
{
    public WindowConfigs(WorkspaceConfigs parent)
    {
        super(parent);
        setView(new ViewConfigs(this, "gui.ichunutil.configs.options"));
        pos(20, 20);
        size(120, 300);
        disableUndocking();
        disableDrag();
        disableBringToFront();
    }
}
