package com.craisinlord.morph.common.biomass;

import com.craisinlord.morph.Constants;

import com.google.gson.JsonSyntaxException;
import com.craisinlord.morph.ichunutil.common.util.IOUtil;
import com.craisinlord.morph.api.biomass.BiomassUpgradeInfo;
import com.craisinlord.morph.api.event.MorphLoadResourceEvent;
import com.craisinlord.morph.common.Morph;
import com.craisinlord.morph.common.resource.ResourceHandler;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

public class BiomassUpgradeHandler
{
    public static final HashMap<String, BiomassUpgradeInfo> BIOMASS_UPGRADES = new HashMap<>(); //TODO do I want to do it like this?

    public static void loadBiomassUpgrades()
    {
        BIOMASS_UPGRADES.clear();

        HashMap<String, BiomassUpgradeInfo> upgradeMap = new HashMap<>();
        try
        {
            IOUtil.scourDirectoryForFiles(ResourceHandler.getMorphDir().resolve("biomass"), p -> {
                if(p.getFileName().toString().endsWith(".json"))
                {
                    File file = p.toFile();
                    try
                    {
                        BiomassUpgradeInfo upgradeInfo = ResourceHandler.GSON.fromJson(FileUtils.readFileToString(file, "UTF-8"), BiomassUpgradeInfo.class);
                        if(upgradeInfo.id == null)
                        {
                            Constants.LOGGER.error("Biomass Upgrade has no id: {}", file);
                        }
                        else if(upgradeInfo.parentId == null)
                        {
                            Constants.LOGGER.error("Biomass Upgrade has no parent id: {}", file);
                        }
                        else
                        {
                            upgradeMap.put(upgradeInfo.id, upgradeInfo);
                        }
                        return true;
                    }
                    catch(IOException | JsonSyntaxException | IllegalStateException e)
                    {
                        Constants.LOGGER.error("Error reading Biomass Upgrade file: {}", file);
                        e.printStackTrace();
                    }
                }
                return false;
            });
        }
        catch(IOException e)
        {
            Constants.LOGGER.error("Error loading Biomass files.", e);
        }

        upgradeMap.entrySet().removeIf(e -> {
            if(!e.getValue().parentId.equals("root") && !upgradeMap.containsKey(e.getValue().parentId))
            {
                Constants.LOGGER.error("Removing biomass upgrade with ID {} as we cannot find their parent with ID {}", e.getValue().id, e.getValue().parentId);
                return true;
            }
            return false;
        });

        BIOMASS_UPGRADES.putAll(upgradeMap);

        Constants.LOGGER.info("Loaded {} Biomass Upgrade(s)", BIOMASS_UPGRADES.size());

        MorphLoadResourceEvent.post(MorphLoadResourceEvent.Type.BIOMASS);
    }
}
