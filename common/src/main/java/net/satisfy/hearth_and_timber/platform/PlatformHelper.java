package net.satisfy.hearth_and_timber.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.platform.Platform;

public class PlatformHelper {
    @ExpectPlatform
    public static boolean isThatchWeatheringEnabled() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int getThatchWeatheringRarity() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static double getSlidingDoorSpeedMultiplier() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean isCompatEnabled() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean isRubblestoneGenerationEnabled() {
        throw new AssertionError();
    }

    public static boolean isCompatLoaded(String modId) {
        return isCompatEnabled() && Platform.isModLoaded(modId);
    }
}
