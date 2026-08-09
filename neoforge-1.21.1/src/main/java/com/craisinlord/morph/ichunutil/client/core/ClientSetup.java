package com.craisinlord.morph.ichunutil.client.core;

import com.craisinlord.morph.ichunutil.common.iChunUtil;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

public class ClientSetup {
    public static ConfigClient configClient;
    public static EventHandlerClient eventHandlerClient;

    public static void init(IEventBus bus, ModContainer modContainer) {
        ResourceHelper.init();
        configClient = new ConfigClient().init();
        NeoForge.EVENT_BUS.register(eventHandlerClient = new EventHandlerClient());

        bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> {
            iChunUtil.LOGGER.info("Registering {} key mappings for iChunUtil", com.craisinlord.morph.ichunutil.client.key.KeyBind.KEY_MAPPINGS.size());
            com.craisinlord.morph.ichunutil.client.key.KeyBind.KEY_MAPPINGS.forEach(event::register);
        });

        modContainer.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                (mc, parent) -> new com.craisinlord.morph.ichunutil.client.gui.config.WorkspaceConfigs(parent));
    }
}
