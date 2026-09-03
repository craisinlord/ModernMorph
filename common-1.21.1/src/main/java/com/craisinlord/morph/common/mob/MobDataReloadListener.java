package com.craisinlord.morph.common.mob;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.api.mob.MobData;
import com.craisinlord.morph.common.resource.ResourceHandler;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MobDataReloadListener extends SimplePreparableReloadListener<Map<ResourceLocation, MobData>>
{
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "mob_data");
    private static final FileToIdConverter CONVERTER = FileToIdConverter.json("morph/mob");

    @Override
    protected Map<ResourceLocation, MobData> prepare(ResourceManager resourceManager, ProfilerFiller profiler)
    {
        Map<ResourceLocation, MobData> result = new HashMap<>();

        for(Map.Entry<ResourceLocation, Resource> entry : CONVERTER.listMatchingResources(resourceManager).entrySet())
        {
            try(InputStream stream = entry.getValue().open())
            {
                String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();

                if(!jsonObject.has("forEntity"))
                {
                    Constants.LOGGER.error("Error reading Mob Data file, no forEntity: {}", entry.getKey());
                    continue;
                }

                ResourceLocation forEntity = ResourceLocation.parse(jsonObject.get("forEntity").getAsString());
                if(!BuiltInRegistries.ENTITY_TYPE.containsKey(forEntity))
                {
                    continue;
                }

                if(result.containsKey(forEntity))
                {
                    Constants.LOGGER.warn("We already have another Mob Data for {}", forEntity);
                }

                MobData mobData = ResourceHandler.GSON.fromJson(json, MobData.class);
                result.put(forEntity, mobData);
            }
            catch(IOException | JsonSyntaxException | IllegalStateException e)
            {
                Constants.LOGGER.error("Error reading Mob Data file: {}", entry.getKey());
                e.printStackTrace();
            }
        }

        return result;
    }

    @Override
    protected void apply(Map<ResourceLocation, MobData> result, ResourceManager resourceManager, ProfilerFiller profiler)
    {
        MobDataHandler.setMobData(result);
        Constants.LOGGER.info("Loaded {} Mob Data(s) from data/*/morph/mob/", result.size());
        com.craisinlord.morph.api.event.MorphLoadResourceEvent.post(com.craisinlord.morph.api.event.MorphLoadResourceEvent.Type.MOB);
    }
}
