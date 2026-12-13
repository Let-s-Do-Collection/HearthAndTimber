package net.satisfy.hearth_and_timber.neoforge.core.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.satisfy.hearth_and_timber.platform.PlatformHelper;

public record CompatEnabledCondition(String mod) implements ICondition {
    public static final MapCodec<CompatEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("mod").forGetter(CompatEnabledCondition::mod)
    ).apply(instance, CompatEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return PlatformHelper.isCompatLoaded(mod);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
