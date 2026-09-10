package com.craisinlord.morph.ichunutil.client.core;

import com.craisinlord.morph.ichunutil.common.iChunUtil;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.common.MinecraftForge;

public class ClientSetup {
    public static ConfigClient configClient;
    public static EventHandlerClient eventHandlerClient;

    public static void init(IEventBus bus, ModContainer modContainer) {
        ResourceHelper.init();
        configClient = new ConfigClient().init();
        MinecraftForge.EVENT_BUS.register(eventHandlerClient = new EventHandlerClient());

        bus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) -> {
            iChunUtil.LOGGER.info("Registering {} key mappings for iChunUtil", com.craisinlord.morph.ichunutil.client.key.KeyBind.KEY_MAPPINGS.size());
            com.craisinlord.morph.ichunutil.client.key.KeyBind.KEY_MAPPINGS.forEach(event::register);
        });

        modContainer.registerExtensionPoint(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs(parent)));
    }
}
