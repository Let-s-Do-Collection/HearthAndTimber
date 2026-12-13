package net.satisfy.hearth_and_timber.fabric.core.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "hearth_and_timber")
@Config.Gui.Background("hearth_and_timber:textures/block/thatch.png")
public class HearthAndTimberFabricConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    @ConfigEntry.Gui.Tooltip
    public ThatchSettings thatch = new ThatchSettings();

    @ConfigEntry.Gui.CollapsibleObject
    @ConfigEntry.Gui.Tooltip
    public DoorsSettings doors = new DoorsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    @ConfigEntry.Gui.Tooltip
    public WorldGenerationSettings worldGeneration = new WorldGenerationSettings();

    @ConfigEntry.Gui.CollapsibleObject
    @ConfigEntry.Gui.Tooltip
    public CompatSettings compat = new CompatSettings();

    public static class ThatchSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableThatchWeathering = true;
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 100000)
        public int thatchWeatheringRarity = 18000;
    }

    public static class DoorsSettings {
        @ConfigEntry.Gui.Tooltip
        public double slidingDoorSpeedMultiplier = 1.0;
    }

    public static class WorldGenerationSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.Gui.RequiresRestart
        public boolean enableRubblestoneGeneration = true;
    }

    public static class CompatSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.Gui.RequiresRestart
        public boolean enableCompat = true;
    }

    @Override
    public void validatePostLoad() {
        doors.slidingDoorSpeedMultiplier = Math.max(0.25, Math.min(4.0, doors.slidingDoorSpeedMultiplier));
    }
}
