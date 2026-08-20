package com.deepdrilling.blockentities.sludgepump;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;

/**
 * A tank that only fills through drilling ({@link #forceInsert}); pipes can only drain it.
 */
public class SludgePumpTank extends FluidTank {
    public SludgePumpTank(int capacity, Runnable onChange) {
        super(capacity);
        this.onChange = onChange;
    }

    private final Runnable onChange;

    public void forceInsert(Fluid insertedFluid, int forcedAmount) {
        if (fluid.isEmpty()) {
            fluid = new FluidStack(insertedFluid, forcedAmount);
        } else if (fluid.is(insertedFluid)) {
            fluid.grow(forcedAmount);
        } else {
            return;
        }
        onContentsChanged();
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
        FluidStack drained = super.drain(maxDrain, action);
        return drained;
    }

    @Override
    protected void onContentsChanged() {
        onChange.run();
    }
}
