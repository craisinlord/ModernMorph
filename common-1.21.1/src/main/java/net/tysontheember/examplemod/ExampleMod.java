package net.tysontheember.examplemod;

import net.tysontheember.examplemod.platform.PlatformHelper;

public final class ExampleMod {

    public static void init() {
        Constants.LOGGER.info("{} {} initializing on {}", Constants.MOD_NAME,
            PlatformHelper.getInstance().getModVersion(),
            PlatformHelper.getInstance().getPlatformName());
    }

    private ExampleMod() {
    }
}
