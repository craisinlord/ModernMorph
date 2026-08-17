package com.craisinlord.morph;

import com.craisinlord.morph.Constants;

import com.craisinlord.morph.platform.PlatformHelper;

public final class Morph {

    public static void init() {
        Constants.LOGGER.info("{} {} initializing on {}", Constants.MOD_NAME,
            PlatformHelper.getInstance().getModVersion(),
            PlatformHelper.getInstance().getPlatformName());
    }

    private Morph() {
    }
}
