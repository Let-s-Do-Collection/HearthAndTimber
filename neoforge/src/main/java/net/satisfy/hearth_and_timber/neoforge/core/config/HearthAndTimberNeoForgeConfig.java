package net.satisfy.hearth_and_timber.neoforge.core.config;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class HearthAndTimberNeoForgeConfig {
    public static final ModConfigSpec COMMON_CONFIG;
    public static final ModConfigSpec STARTUP_CONFIG;

    public static final ModConfigSpec.BooleanValue ENABLE_THATCH_WEATHERING;
    public static final ModConfigSpec.IntValue THATCH_WEATHERING_RARITY;
    public static final ModConfigSpec.DoubleValue SLIDING_DOOR_SPEED_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_RUBBLESTONE_GENERATION;
    public static final ModConfigSpec.BooleanValue ENABLE_COMPAT;

    public static boolean enableThatchWeathering = true;
    public static int thatchWeatheringRarity = 18000;
    public static double slidingDoorSpeedMultiplier = 1.0;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("How thatch ages over time.").push("Thatch");
        ENABLE_THATCH_WEATHERING = builder.comment("Thatch slowly ages from fresh to weathered, drying and aged.").define("enableThatchWeathering", true);
        THATCH_WEATHERING_RARITY = builder.comment("On average, one in how many random ticks a thatch block ages one step. Higher numbers make thatch age slower.").defineInRange("thatchWeatheringRarity", 18000, 1, 100000);
        builder.pop();
        builder.comment("Sliding barn, stable and hayloft doors.").push("Doors");
        SLIDING_DOOR_SPEED_MULTIPLIER = builder.comment("How fast sliding doors open and close. 1.0 = normal speed, 2.0 = twice as fast.").defineInRange("slidingDoorSpeedMultiplier", 1.0, 0.25, 4.0);
        builder.pop();
        COMMON_CONFIG = builder.build();

        ModConfigSpec.Builder startup = new ModConfigSpec.Builder();
        startup.comment("What generates in new chunks. Changes need a game restart.").push("World Generation");
        ENABLE_RUBBLESTONE_GENERATION = startup.comment("Groutless rubblestone generates as ore veins underground in the Overworld.").gameRestart().define("enableRubblestoneGeneration", true);
        startup.pop();
        startup.comment("Blocks made from the woods of other Let's Do mods. Changes need a game restart.").push("Compat");
        ENABLE_COMPAT = startup.comment("Adds shingles, beams, supports, pillars, railings, window casings and boards for the woods of other Let's Do mods when they are installed. Server and players must use the same setting. Turning it off removes these blocks from existing worlds.").gameRestart().define("enableCompat", true);
        startup.pop();
        STARTUP_CONFIG = startup.build();
    }

    public static void onLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == COMMON_CONFIG) {
            sync();
        }
    }

    public static void onReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == COMMON_CONFIG) {
            sync();
        }
    }

    public static void sync() {
        enableThatchWeathering = ENABLE_THATCH_WEATHERING.get();
        thatchWeatheringRarity = THATCH_WEATHERING_RARITY.get();
        slidingDoorSpeedMultiplier = SLIDING_DOOR_SPEED_MULTIPLIER.get();
    }
}
