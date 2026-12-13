package net.satisfy.hearth_and_timber.neoforge.core.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.satisfy.hearth_and_timber.platform.PlatformHelper;

public record RubblestoneGenerationCondition() implements ICondition {
    public static final RubblestoneGenerationCondition INSTANCE = new RubblestoneGenerationCondition();
    public static final MapCodec<RubblestoneGenerationCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(IContext context) {
        return PlatformHelper.isRubblestoneGenerationEnabled();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
