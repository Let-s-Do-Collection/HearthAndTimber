package net.satisfy.hearth_and_timber.neoforge.core.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.satisfy.hearth_and_timber.HearthAndTimber;

public final class HearthAndTimberConditions {
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, HearthAndTimber.MOD_ID);

    static {
        CONDITION_CODECS.register("compat_enabled", () -> CompatEnabledCondition.CODEC);
        CONDITION_CODECS.register("rubblestone_generation_enabled", () -> RubblestoneGenerationCondition.CODEC);
    }

    private HearthAndTimberConditions() {
    }

    public static void register(IEventBus modEventBus) {
        CONDITION_CODECS.register(modEventBus);
    }
}
