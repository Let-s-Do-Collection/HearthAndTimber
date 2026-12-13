package net.satisfy.hearth_and_timber.platform.neoforge;

import net.satisfy.hearth_and_timber.neoforge.core.config.HearthAndTimberNeoForgeConfig;
import net.satisfy.hearth_and_timber.platform.PlatformHelper;

public class PlatformHelperImpl extends PlatformHelper {
    public static boolean isThatchWeatheringEnabled() {
        return HearthAndTimberNeoForgeConfig.enableThatchWeathering;
    }

    public static int getThatchWeatheringRarity() {
        return HearthAndTimberNeoForgeConfig.thatchWeatheringRarity;
    }

    public static double getSlidingDoorSpeedMultiplier() {
        return HearthAndTimberNeoForgeConfig.slidingDoorSpeedMultiplier;
    }

    public static boolean isCompatEnabled() {
        return HearthAndTimberNeoForgeConfig.ENABLE_COMPAT.get();
    }

    public static boolean isRubblestoneGenerationEnabled() {
        return HearthAndTimberNeoForgeConfig.ENABLE_RUBBLESTONE_GENERATION.get();
    }
}
