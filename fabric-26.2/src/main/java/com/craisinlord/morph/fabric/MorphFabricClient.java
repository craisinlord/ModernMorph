package com.craisinlord.morph.fabric;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.client.config.ConfigClient;
import com.craisinlord.morph.client.core.KeyBinds;
import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.client.entity.EntityBiomassAbility;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MorphFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Identifier acquisitionId = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "acquisition");
        EntityType<EntityAcquisition> acquisitionType = EntityType.Builder.<EntityAcquisition>of(EntityAcquisition::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, acquisitionId));
        Registry.register(BuiltInRegistries.ENTITY_TYPE, acquisitionId, acquisitionType);
        Morph.acquisitionEntityType = acquisitionType;

        Identifier biomassAbilityId = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "biomass_ability");
        EntityType<EntityBiomassAbility> biomassAbilityType = EntityType.Builder.<EntityBiomassAbility>of(EntityBiomassAbility::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, biomassAbilityId));
        Registry.register(BuiltInRegistries.ENTITY_TYPE, biomassAbilityId, biomassAbilityType);
        Morph.biomassAbilityEntityType = biomassAbilityType;

        Morph.configClient = new ConfigClient().init();
        KeyBinds.init();
        registerKeyMappings();

        FabricEventHandlerClient eventHandlerClient = new FabricEventHandlerClient();
        Morph.clientEventHandler = eventHandlerClient;
        eventHandlerClient.register();
    }

    private static void registerKeyMappings()
    {
        try
        {
            Class<?> helperClass = Class.forName("net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper");
            var method = helperClass.getMethod("registerKeyBinding", net.minecraft.client.KeyMapping.class);
            for (var keyMapping : KeyBind.KEY_MAPPINGS)
            {
                method.invoke(null, keyMapping);
            }
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException("Unable to register Fabric key mappings", e);
        }
    }
}
