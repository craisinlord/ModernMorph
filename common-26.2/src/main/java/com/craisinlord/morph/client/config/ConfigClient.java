package com.craisinlord.morph.client.config;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.ichunutil.common.config.ConfigBase;
import com.craisinlord.morph.ichunutil.common.config.annotations.CategoryDivider;
import com.craisinlord.morph.ichunutil.common.config.annotations.Prop;

import javax.annotation.Nonnull;

public class ConfigClient extends ConfigBase
{
    @CategoryDivider(name = "clientOnly")
    @Prop(min = 0)
    public int selectorDistanceFromTop = 30;

    @Prop(min = 0, max = 30)
    public double selectorScale = 1D;

    public boolean selectorAllowMouseControl = false;

    @Prop(min = 0D, max = 1D)
    public double radialScale = 0.75D;

    @Prop(min = 0, max = 3)
    public int acquisitionPlayAnimation = 0;

    @Prop(min = 3, max = 100)
    public int acquisitionTendrilMaxChild = 10;

    @Prop(min = 0, max = 100)
    public int acquisitionTendrilPartOpacity = 5;

    public boolean morphAllowHandOverride = false;
    public boolean morphDisableRidingPlayerRenderInFirstPerson = false;

    @Prop(min = 0, max = 2)
    public int biomassBarMode = 0;

    @Prop(min = 0, max = 2)
    public int guiMinecraftStyle = 2;

    public ConfigClient()
    {
        super(Constants.MOD_ID + "-client.toml");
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
    public ConfigType getConfigType()
    {
        return ConfigType.CLIENT;
    }
}
