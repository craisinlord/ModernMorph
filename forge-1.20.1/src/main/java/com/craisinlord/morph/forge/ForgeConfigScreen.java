package com.craisinlord.morph.forge;

public class ForgeConfigScreen
{
    public static void register(net.minecraftforge.fml.ModContainer modContainer)
    {
        modContainer.registerExtensionPoint(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs(parent)));
    }
}

