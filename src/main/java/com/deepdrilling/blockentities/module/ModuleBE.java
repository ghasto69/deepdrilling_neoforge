package com.deepdrilling.blockentities.module;

import com.deepdrilling.blockentities.drillcore.DrillCoreBE;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public abstract class ModuleBE extends KineticBlockEntity implements Module {
    @Nullable
    DrillCoreBE attachedDrill;
    public ModuleBE(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Nullable
    public DrillCoreBE findDrillBE(Level level, BlockPos pos) {
        if (getAttachedDrill() != null)
            return getAttachedDrill();
        for (int i = 1; i < DrillCoreBE.searchDist + 1; i++) {
            DrillCoreBE candidate = drillAt(level, pos.relative(getModuleAxis(), i));
            if (candidate == null)
                candidate = drillAt(level, pos.relative(getModuleAxis(), -i));
            if (candidate != null)
                return candidate;
        }
        return null;
    }

    @Nullable
    private static DrillCoreBE drillAt(Level level, BlockPos pos) {
        // never force-load neighboring chunks; a drill crossing a chunk border must not
        // trigger synchronous chunk loads from a lazy tick
        if (!level.isLoaded(pos))
            return null;
        return level.getBlockEntity(pos) instanceof DrillCoreBE drill && !drill.isRemoved() ? drill : null;
    }

    /**
     * Evaluated from nearest module to furthest: if any name already exists, this module does not apply any effects
     */
    public Set<ResourceLocation> getMutuallyExclusiveNames() {
        return Set.of();
    }

    public @Nullable DrillCoreBE getAttachedDrill() {
        if (attachedDrill != null && attachedDrill.isRemoved())
            attachedDrill = null;
        return attachedDrill;
    }

    public Direction.Axis getModuleAxis() {
        if (getBlockState().hasProperty(BlockStateProperties.AXIS)) {
            return getBlockState().getValue(BlockStateProperties.AXIS);
        }
        return getBlockState().getValue(BlockStateProperties.FACING).getAxis();
    }

    @Override
    public MutableComponent getName() {
        return getBlockState().getBlock().getName();
    }

    /**
     * Called on placement (from normal game logic, never during unload) to hook up with a drill core.
     */
    public void attachToDrill() {
        if (level == null)
            return;
        attachedDrill = findDrillBE(level, getBlockPos());
        if (attachedDrill != null)
            attachedDrill.markModulesDirty();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (getAttachedDrill() == null && level != null) {
            attachedDrill = findDrillBE(level, getBlockPos());
            if (attachedDrill != null)
                attachedDrill.markModulesDirty();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        // This runs on block destruction AND chunk unload. It must never touch the level:
        // scanning for neighbors here caused ConcurrentModificationExceptions inside
        // LevelChunk.clearAllBlockEntities() during unload, aborting the chunk save and
        // rolling back every chunk around the drill (issue #26 upstream).
        // Setting a flag on the cached core is safe - the core re-scans on its next tick.
        if (attachedDrill != null) {
            attachedDrill.markModulesDirty();
            attachedDrill = null;
        }
    }
}
