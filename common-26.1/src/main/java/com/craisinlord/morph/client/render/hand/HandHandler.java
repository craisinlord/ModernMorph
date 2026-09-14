package com.craisinlord.morph.client.render.hand;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.api.event.MorphLoadResourceEvent;
import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.common.resource.ResourceHandler;
import com.craisinlord.morph.ichunutil.client.model.TabulaModelRenderer;
import com.craisinlord.morph.ichunutil.common.util.IOUtil;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.apache.commons.io.FileUtils;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public final class HandHandler
{
    public interface HandInfo
    {
        TabulaModelRenderer[] getHandParts(HumanoidArm arm, EntityModel model);

        PoseStack[] getPlacementCorrectors(HumanoidArm arm);

        boolean setup();

        Class<? extends EntityModel> getModelClass();
    }

    private static final HashMap<Class<? extends EntityModel>, HandInfo> MODEL_HAND_INFO = new HashMap<>();
    private static final Gson GSON = new Gson();

    public static HandHandler instance = new HandHandler();

    private MorphInfo lastMorphInfo;
    private float lastPartialTick;

    public void updateLastMorphInfo()
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.isRemoved())
        {
            lastMorphInfo = MorphHandler.INSTANCE.getMorphInfo(mc.player);
            lastPartialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        }
    }

    public boolean renderInteractionHand(AvatarRenderer<?> playerRenderer, PoseStack stack, SubmitNodeCollector collector, int light, LocalPlayer player, Identifier texture, boolean slimModel)
    {
        return false;
    }

    public static void setState(boolean allowed)
    {
    }

    @Nullable
    private static HandInfo getHandInfo(Class<? extends EntityModel> clz)
    {
        if(MODEL_HAND_INFO.containsKey(clz))
        {
            return MODEL_HAND_INFO.get(clz);
        }
        HandInfo helper = null;
        Class<?> clzz = clz.getSuperclass();
        if(clzz != EntityModel.class && EntityModel.class.isAssignableFrom(clzz))
        {
            helper = getHandInfo((Class<? extends EntityModel>)clzz);
        }
        MODEL_HAND_INFO.put(clz, helper);
        return helper;
    }

    public static void loadHandInfos()
    {
        MODEL_HAND_INFO.clear();

        ArrayList<HandInfo> infos = new ArrayList<>();
        try
        {
            IOUtil.scourDirectoryForFiles(ResourceHandler.getMorphDir().resolve("hand"), p -> {
                if(p.getFileName().toString().endsWith(".json"))
                {
                    try
                    {
                        HandInfo info = GSON.fromJson(FileUtils.readFileToString(p.toFile(), "UTF-8"), HandInfoImpl.class);
                        if(info.setup())
                        {
                            infos.add(info);
                            return true;
                        }
                    }
                    catch(IOException | JsonSyntaxException | IllegalStateException e)
                    {
                        Constants.LOGGER.error("Error reading file: {}", p, e);
                    }
                    return false;
                }
                return false;
            });
        }
        catch(IOException e)
        {
            Constants.LOGGER.error("Error reading Hand Infos", e);
        }
        for(HandInfo info : infos)
        {
            if(MODEL_HAND_INFO.containsKey(info.getModelClass()))
            {
                Constants.LOGGER.warn("Hand Info for {} already exists!", info.getModelClass());
            }
            MODEL_HAND_INFO.put(info.getModelClass(), info);
        }

        Constants.LOGGER.info("Loaded {} Hand Info(s)", MODEL_HAND_INFO.size());

        MorphLoadResourceEvent.post(MorphLoadResourceEvent.Type.InteractionHand);
    }
}
