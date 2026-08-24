package com.craisinlord.morph.fabric;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.client.config.ConfigClient;
import com.craisinlord.morph.client.core.KeyBinds;
import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.client.entity.EntityBiomassAbility;
import com.craisinlord.morph.client.render.RenderEntityAcquisition;
import com.craisinlord.morph.client.render.RenderEntityBiomassAbility;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MorphFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityType<EntityAcquisition> acquisitionType = EntityType.Builder.<EntityAcquisition>of(EntityAcquisition::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .build("acquisition");
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "acquisition"), acquisitionType);
        Morph.acquisitionEntityType = acquisitionType;

        EntityType<EntityBiomassAbility> biomassAbilityType = EntityType.Builder.<EntityBiomassAbility>of(EntityBiomassAbility::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .build("biomass_ability");
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "biomass_ability"), biomassAbilityType);
        Morph.biomassAbilityEntityType = biomassAbilityType;

        EntityRendererRegistry.register(acquisitionType, RenderEntityAcquisition::new);
        EntityRendererRegistry.register(biomassAbilityType, RenderEntityBiomassAbility::new);

        Morph.configClient = new ConfigClient().init();

        KeyBinds.init();
        KeyBind.KEY_MAPPINGS.forEach(KeyBindingHelper::registerKeyBinding);

        FabricEventHandlerClient eventHandlerClient = new FabricEventHandlerClient();
        Morph.clientEventHandler = eventHandlerClient;
        eventHandlerClient.register();
    }
}
