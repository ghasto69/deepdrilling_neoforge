package com.deepdrilling;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import net.minecraft.world.level.block.Block;

/**
 * Create 6 removed BlockStressDefaults; addons register stress impacts through
 * {@link BlockStressValues} instead of Create's config.
 */
public class DStress {
    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setImpact(double value) {
        return builder -> builder.onRegister(block -> BlockStressValues.IMPACTS.register(block, () -> value));
    }
}
