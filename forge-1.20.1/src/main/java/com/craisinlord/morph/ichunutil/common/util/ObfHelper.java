package com.craisinlord.morph.ichunutil.common.util;
import net.minecraftforge.fml.loading.FMLLoader;
public class ObfHelper {
    private static boolean devEnvironment;
    public static void detectDevEnvironment() {
        devEnvironment = !net.minecraftforge.fml.loading.FMLLoader.isProduction();
    }
    public static boolean isDevEnvironment() { return devEnvironment; }

    public static final String getHurtSound = "getHurtSound";
    public static final String getDeathSound = "getDeathSound";
    public static final String getSoundVolume = "getSoundVolume";
    public static final String getSoundPitch = "getSoundPitch";
    public static final String onChangedPotionEffect = "onChangedPotionEffect";
}
