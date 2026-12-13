package net.satisfy.hearth_and_timber.platform.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import net.satisfy.hearth_and_timber.fabric.core.config.HearthAndTimberFabricConfig;
import net.satisfy.hearth_and_timber.platform.PlatformHelper;

public class PlatformHelperImpl extends PlatformHelper {
    private static HearthAndTimberFabricConfig config() {
        return AutoConfig.getConfigHolder(HearthAndTimberFabricConfig.class).getConfig();
    }

    public static boolean isThatchWeatheringEnabled() {
        return config().thatch.enableThatchWeathering;
    }

    public static int getThatchWeatheringRarity() {
        return config().thatch.thatchWeatheringRarity;
    }

    public static double getSlidingDoorSpeedMultiplier() {
        return config().doors.slidingDoorSpeedMultiplier;
    }

    public static boolean isCompatEnabled() {
        return config().compat.enableCompat;
    }

    public static boolean isRubblestoneGenerationEnabled() {
        return config().worldGeneration.enableRubblestoneGeneration;
    }
}
