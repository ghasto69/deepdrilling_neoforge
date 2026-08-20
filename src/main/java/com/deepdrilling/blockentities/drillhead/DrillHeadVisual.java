package com.deepdrilling.blockentities.drillhead;

import com.deepdrilling.DPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Like {@link OrientedRotatingVisual#of} but picks the partial model matching the
 * specific drill head block.
 */
public class DrillHeadVisual extends OrientedRotatingVisual<DrillHeadBE> {
    public DrillHeadVisual(VisualizationContext context, DrillHeadBE blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Direction.SOUTH,
                blockEntity.getBlockState().getValue(BlockStateProperties.FACING),
                Models.partial(DPartialModels.getDrillHeadModel(blockEntity.getBlockState())));
    }
}
