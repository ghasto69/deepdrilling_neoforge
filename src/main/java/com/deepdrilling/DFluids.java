package com.deepdrilling;

import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public class DFluids {
    public static final FluidEntry<BaseFlowingFluid.Flowing> SLUDGE = DrillMod.REGISTRATE
            .fluid("sludge", DrillMod.id("block/sludge_still"), DrillMod.id("block/sludge_flow"))
            .lang("Sludge")
            .tag(FluidTags.WATER)
            .properties(b -> b.viscosity(2000)
                    .density(2000))
            .fluidProperties(p -> p.levelDecreasePerBlock(2)
                    .tickRate(30)
                    .explosionResistance(100))
            .source(BaseFlowingFluid.Source::new)
            .bucket(BucketItem::new)
            .build()
            .register();

    /**
     * @return the source variant, id {@code deepdrilling:sludge}
     */
    public static Fluid getSludge() {
        return SLUDGE.get().getSource();
    }

    public static void init() {}
}
