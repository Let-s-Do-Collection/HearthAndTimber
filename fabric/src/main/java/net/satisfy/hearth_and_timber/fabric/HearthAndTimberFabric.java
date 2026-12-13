package net.satisfy.hearth_and_timber.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.satisfy.hearth_and_timber.HearthAndTimber;
import net.satisfy.hearth_and_timber.fabric.core.HearthAndTimberFabricWorldgen;
import net.satisfy.hearth_and_timber.fabric.core.condition.CompatEnabledCondition;
import net.satisfy.hearth_and_timber.fabric.core.config.HearthAndTimberFabricConfig;

import java.util.Optional;

public class HearthAndTimberFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AutoConfig.register(HearthAndTimberFabricConfig.class, GsonConfigSerializer::new);
        CompatEnabledCondition.register();
        HearthAndTimber.init();
        HearthAndTimberFabricWorldgen.init();
    }
}
