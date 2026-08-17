package com.craisinlord.morph.common.config;

import com.craisinlord.morph.Constants;

import com.craisinlord.morph.ichunutil.common.config.ConfigBase;
import com.craisinlord.morph.ichunutil.common.config.annotations.CategoryDivider;
import com.craisinlord.morph.ichunutil.common.config.annotations.Prop;
import com.craisinlord.morph.api.morph.AttributeConfig;
import com.craisinlord.morph.common.Morph;
import com.craisinlord.morph.common.mode.MorphModeType;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;

import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

public class ConfigServer extends ConfigBase
{
    @CategoryDivider(name = "morph")
    @Prop(min = 1) //1 second so that morphs can complete
    public int morphTime = 100; // 5 seconds

    public boolean aggressiveSizeRecalculation = false;
    public boolean healthScale = true;

    private List<String> supportedAttributes = Util.make(new ArrayList<>(), list -> {
        list.add("minecraft:generic.max_health;more");
        list.add("minecraft:generic.knockback_resistance;more");
        list.add("minecraft:generic.movement_speed;more;0.1");
        list.add("minecraft:generic.attack_damage;more");
        list.add("minecraft:generic.attack_knockback;more");
        list.add("minecraft:generic.attack_speed;more");
        list.add("minecraft:generic.armor;more");
        list.add("minecraft:generic.luck;more");
        list.add("minecraft:horse.jump_strength;more");

        list.add("neoforge:swim_speed;more");
        list.add("neoforge:reach_distance;more");
    });

    public List<String> disabledTraits = new ArrayList<>();

    public boolean silentMorphs = false;

    @CategoryDivider(name = "biomass")
    @Prop(min = 0)
    public double biomassValue = 0.3D; //how much of the space the entity takes up to actually consider as biomass. Also essentially a configurable ratio

    public boolean biomassBypassAdvancement = false;

    @CategoryDivider(name = "gameplay")
    private List<String> disabledMobs = Util.make(new ArrayList<>(), list -> {
        list.add("minecraft:armor_stand");
    });

    public MorphModeType morphMode = MorphModeType.CLASSIC;

    public boolean biomassSkinWhilstInvisible = true;

    @CategoryDivider(name = "morphMode")
    public boolean commandAllowSelector = false;

    public boolean classicUpgradeTraits = false;

    @CategoryDivider(name = "playerFilter")
    public FilterType biomassFilterType = FilterType.DENY;

    public List<String> biomassFilterNames = new ArrayList<>();

    public FilterType morphFilterType = FilterType.DENY;

    public List<String> morphFilterNames = new ArrayList<>();

    public FilterType selectorFilterType = FilterType.DENY;

    public List<String> selectorFilterNames = new ArrayList<>();

    //======================================================//

    public transient ArrayList<Pattern> disabledMobsID = new ArrayList<>();
    public transient HashMap<ResourceLocation, AttributeConfig> supportedAttributesMap = new HashMap<>();

    @Override
    public void onConfigLoaded()
    {
        MorphModeType morphMode = this.morphMode;
        if(morphMode == MorphModeType.DEFAULT) //TODO remove this to enable default mode
        {
            morphMode = MorphModeType.CLASSIC;
        }
        MorphHandler.INSTANCE.setMorphMode(morphMode);

        parseDisabledMobs();

        parseSupportedAttributes();
    }

    private void parseDisabledMobs()
    {
        disabledMobsID.clear();

        for(String disabledMob : disabledMobs)
        {
            disabledMobsID.add(Pattern.compile(disabledMob));
        }
    }

    private void parseSupportedAttributes()
    {
        supportedAttributesMap.clear();

        for(String supportedAttribute : supportedAttributes)
        {
            List<String> split = MorphHandler.ON_SEMI_COLON.splitToList(supportedAttribute);
            if(split.size() < 2)
            {
                Constants.LOGGER.error("Error parsing supported attribute config: {}", supportedAttribute);
                continue;
            }

            ResourceLocation rl = ResourceLocation.parse(split.get(0));
            boolean more = split.get(1).equalsIgnoreCase("more");
            Double cap = null;

            if(split.size() == 3)
            {
                try
                {
                    cap = Double.parseDouble(split.get(2));
                }
                catch(NumberFormatException e)
                {
                    Constants.LOGGER.error("Error parsing supported attribute config, invalid cap: {}", supportedAttribute);
                }
            }

            supportedAttributesMap.put(rl, new AttributeConfig(more, cap));
        }
    }

    @Nonnull
    @Override
    public String getModId()
    {
        return Constants.MOD_ID;
    }

    @Nonnull
    @Override
    public String getConfigName()
    {
        return Constants.MOD_NAME;
    }

    @Nonnull
    @Override
    public ConfigBase.ConfigType getConfigType()
    {
        return ConfigBase.ConfigType.SERVER;
    }
}
