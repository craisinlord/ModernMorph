package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.MobData;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.client.config.ConfigClient;
import com.craisinlord.morph.client.core.KeyBinds;
import com.craisinlord.morph.client.entity.EntityAcquisition;
import com.craisinlord.morph.client.entity.EntityBiomassAbility;
import com.craisinlord.morph.common.mob.MobDataHandler;
import com.craisinlord.morph.common.mob.TraitHandler;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.packet.*;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import com.craisinlord.morph.ichunutil.common.network.PacketChannel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiConsumer;

@Mod(Constants.MOD_ID)
public class MorphNeoForge
{
    public static NeoForgeEventHandlerClient eventHandlerClient;
    public static NeoForgeEventHandlerServer eventHandlerServer;

    public MorphNeoForge(net.neoforged.bus.api.IEventBus bus, net.neoforged.fml.ModContainer modContainer)
    {
        NeoForgeNetworkTransport.setModEventBus(bus);

        Morph.init();

        Sounds.REGISTRY.register(bus);
        MorphAttachments.ATTACHMENT_TYPES.register(bus);

        bus.addListener(this::onCommonSetup);
        bus.addListener(this::processIMC);
        bus.addListener(this::finishLoading);

        NeoForge.EVENT_BUS.register(eventHandlerServer = new NeoForgeEventHandlerServer());

        MorphApi.setApiImpl(MorphHandler.INSTANCE);

        NeoForgeTraits.register();
        Morph.channel = new PacketChannel(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "morph_info"), "5",
                PacketPlayerData.class,
                PacketRequestMorphInfo.class,
                PacketMorphInfo.class,
                PacketUpdateMorph.class,
                PacketSessionSync.class,
                PacketMorphInput.class,
                PacketAcquisition.class,
                PacketUpdateBiomassValue.class,
                PacketUpdateBiomassUpgrades.class,
                PacketInvalidateClientHealth.class,
                PacketOpenGenerator.class,
                PacketAbility.class,
                PacketTriggerAnimation.class,
                PacketSyncNativeAbilityState.class
        );
        Morph.channel.register();

        if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) {
            Morph.configClient = new ConfigClient().init();
            KeyBinds.init();
            bus.addListener(MorphNeoForge.EntityTypes::onEntityTypeRegistry);
            bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) ->
                    KeyBind.KEY_MAPPINGS.forEach(event::register));
            bus.addListener(this::onClientSetup);
            NeoForge.EVENT_BUS.register(eventHandlerClient = new NeoForgeEventHandlerClient());
            Morph.clientEventHandler = eventHandlerClient;
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event)
    {
    }

    @OnlyIn(Dist.CLIENT)
    private void onClientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event)
    {
    }

    private void processIMC(InterModProcessEvent event)
    {
        event.getIMCStream(m -> m.equalsIgnoreCase("trait")).forEach(msg -> {
            Object o = msg.messageSupplier().get();
            if(o instanceof Class<?> clz)
            {
                if(Trait.class.isAssignableFrom(clz))
                {
                    try
                    {
                        Trait t = (Trait)clz.getDeclaredConstructor().newInstance();
                        if(t.type != null && !t.type.isEmpty())
                        {
                            TraitHandler.registerTrait(t.type, (Class<? extends Trait>)clz);
                            Constants.LOGGER.info("IMC: Registering trait type {} from mod {}", t.type, msg.senderModId());
                        }
                        else
                        {
                            Constants.LOGGER.warn("IMC: Invalid trait type from {}", msg.senderModId());
                        }
                    }
                    catch(ReflectiveOperationException e)
                    {
                        Constants.LOGGER.error("IMC: Error retrieving trait type from {}", msg.senderModId(), e);
                    }
                }
                else
                {
                    Constants.LOGGER.warn("IMC: Non-Trait class type trait from {}", msg.senderModId());
                }
            }
            else
            {
                Constants.LOGGER.warn("IMC: Non-class type trait from {}", msg.senderModId());
            }
        });

        event.getIMCStream(m -> m.equalsIgnoreCase("mob")).forEach(msg -> {
            Object o = msg.messageSupplier().get();
            if(o instanceof MobData data)
            {
                if(data.forEntity != null && !data.forEntity.isEmpty())
                {
                    Identifier rl = Identifier.parse(data.forEntity);
                    MobDataHandler.registerMobData(rl, data);
                    Constants.LOGGER.info("IMC: Registering MobData for {} from mod {}", rl, msg.senderModId());
                }
                else
                {
                    Constants.LOGGER.warn("IMC: Invalid MobData forEntity from {}", msg.senderModId());
                }
            }
            else
            {
                Constants.LOGGER.warn("IMC: Non-MobData object from {}", msg.senderModId());
            }
        });

        event.getIMCStream(m -> m.equalsIgnoreCase("morphSync")).forEach(msg -> {
            Object o = msg.messageSupplier().get();
            if(o instanceof BiConsumer<?, ?> consumer)
            {
                MorphHandler.INSTANCE.getModPlayerMorphSyncConsumers().add((BiConsumer<net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.player.Player>)consumer);
                Constants.LOGGER.info("IMC: Registering morph sync BiConsumer from mod {}", msg.senderModId());
            }
            else
            {
                Constants.LOGGER.warn("IMC: Non-BiConsumer morph sync object from {}", msg.senderModId());
            }
        });

        event.getIMCStream(m -> m.equalsIgnoreCase("variantNbtSetter")).forEach(msg -> {
            Object o = msg.messageSupplier().get();
            if(o instanceof BiConsumer<?, ?> consumer)
            {
                MorphHandler.INSTANCE.getVariantNbtTagSetters().add((BiConsumer<net.minecraft.world.entity.LivingEntity, net.minecraft.nbt.CompoundTag>)consumer);
                Constants.LOGGER.info("IMC: Registering variant NBT setter BiConsumer from mod {}", msg.senderModId());
            }
            else
            {
                Constants.LOGGER.warn("IMC: Non-BiConsumer NBT setter object from {}", msg.senderModId());
            }
        });

        event.getIMCStream(m -> m.equalsIgnoreCase("variantNbtReader")).forEach(msg -> {
            Object o = msg.messageSupplier().get();
            if(o instanceof BiConsumer<?, ?> consumer)
            {
                MorphHandler.INSTANCE.getVariantNbtTagReaders().add((BiConsumer<net.minecraft.world.entity.LivingEntity, net.minecraft.nbt.CompoundTag>)consumer);
                Constants.LOGGER.info("IMC: Registering variant NBT reader BiConsumer from mod {}", msg.senderModId());
            }
            else
            {
                Constants.LOGGER.warn("IMC: Non-BiConsumer NBT reader object from {}", msg.senderModId());
            }
        });
    }

    private void finishLoading(FMLLoadCompleteEvent event)
    {
        com.craisinlord.morph.common.resource.ResourceHandler.loadResources();
    }

    public static class Sounds
    {
        private static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, Constants.MOD_ID);

        public static final DeferredHolder<SoundEvent, SoundEvent> MORPH = REGISTRY.register("morph", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "morph")));
    }

    public static class EntityTypes
    {
        public static EntityType<EntityAcquisition> ACQUISITION;
        public static EntityType<EntityBiomassAbility> BIOMASS_ABILITY;

        private static void onEntityTypeRegistry(final RegisterEvent event) //we're doing it this way because it's a client-side entity and we don't want to sync registry values
        {
            if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
                Identifier acqId = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "acquisition");
                EntityType<EntityAcquisition> acq = EntityType.Builder.<EntityAcquisition>of(EntityAcquisition::new, MobCategory.MISC)
                        .sized(0.1F, 0.1F)
                        .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, acqId));
                event.register(Registries.ENTITY_TYPE, acqId, () -> acq);
                ACQUISITION = acq;
                Morph.acquisitionEntityType = acq;

                Identifier bioId = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "biomass_ability");
                EntityType<EntityBiomassAbility> bio = EntityType.Builder.<EntityBiomassAbility>of(EntityBiomassAbility::new, MobCategory.MISC)
                        .sized(0.1F, 0.1F)
                        .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, bioId));
                event.register(Registries.ENTITY_TYPE, bioId, () -> bio);
                BIOMASS_ABILITY = bio;
                Morph.biomassAbilityEntityType = bio;
            }
        }
    }
}
