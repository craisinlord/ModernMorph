package com.craisinlord.morph.fabric;

import com.craisinlord.morph.common.mob.MobDataReloadListener;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;

public class FabricMobDataReloadListener extends MobDataReloadListener implements IdentifiableResourceReloadListener
{
    @Override
    public ResourceLocation getFabricId()
    {
        return MobDataReloadListener.ID;
    }
}
