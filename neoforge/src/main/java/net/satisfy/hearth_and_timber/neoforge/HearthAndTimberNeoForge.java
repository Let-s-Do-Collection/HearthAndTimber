package net.satisfy.hearth_and_timber.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.satisfy.hearth_and_timber.HearthAndTimber;
import net.satisfy.hearth_and_timber.neoforge.core.condition.HearthAndTimberConditions;
import net.satisfy.hearth_and_timber.neoforge.core.config.HearthAndTimberNeoForgeConfig;

import java.util.Objects;

@Mod(HearthAndTimber.MOD_ID)
public class HearthAndTimberNeoForge {
    public HearthAndTimberNeoForge(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.STARTUP, HearthAndTimberNeoForgeConfig.STARTUP_CONFIG);
        modContainer.registerConfig(ModConfig.Type.COMMON, HearthAndTimberNeoForgeConfig.COMMON_CONFIG);
        IEventBus modEventBus = Objects.requireNonNull(modContainer.getEventBus());
        modEventBus.addListener(HearthAndTimberNeoForgeConfig::onLoad);
        modEventBus.addListener(HearthAndTimberNeoForgeConfig::onReload);
        HearthAndTimberConditions.register(modEventBus);
        HearthAndTimber.init();
    }
}
