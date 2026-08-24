package com.craisinlord.morph;

import com.craisinlord.morph.client.config.ConfigClient;
import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.client.entity.EntityBiomassAbility;
import com.craisinlord.morph.common.config.ConfigServer;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.common.resource.ResourceHandler;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import com.craisinlord.morph.platform.PlatformHelper;
import net.minecraft.world.entity.EntityType;

public final class Morph
{
    public static ConfigServer configServer;
    public static ConfigClient configClient;
    public static PacketChannel channel;

    public static EntityType<EntityAcquisition> acquisitionEntityType;
    public static EntityType<EntityBiomassAbility> biomassAbilityEntityType;

    public static PlayerMorphData clientPlayerMorphData;

    public interface ClientEventHandler
    {
        PlayerMorphData getMorphData();

        com.craisinlord.morph.client.hud.HudHandler getHudHandler();

        void updateMorph(com.craisinlord.morph.api.morph.MorphVariant variant);

        void setPlayerMorphData(PlayerMorphData playerMorphData);

        void updateBiomassHud();

        void handleInput(com.craisinlord.morph.ichunutil.client.key.KeyBind keyBind, boolean isReleased);
    }

    public static ClientEventHandler clientEventHandler;

    public static void init()
    {
        if(!ResourceHandler.setupEnv())
        {
            Constants.LOGGER.error("Error initialising Morph Resource Handler! Terminating init.");
            return;
        }

        configServer = new ConfigServer().init();

        Constants.LOGGER.info("{} {} initializing on {}", Constants.MOD_NAME,
            PlatformHelper.getInstance().getModVersion(),
            PlatformHelper.getInstance().getPlatformName());
    }

    private Morph()
    {
    }

    public static class Advancements
    {
        public static final net.minecraft.resources.ResourceLocation UNLOCK_BIOMASS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "unlock_biomass");
    }
}
