package com.craisinlord.morph.neoforge;

public class NeoForgeConfigScreen
{
    public static void register(net.neoforged.fml.ModContainer modContainer)
    {
        modContainer.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
            (mc, parent) -> new com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs(parent));
    }
}
