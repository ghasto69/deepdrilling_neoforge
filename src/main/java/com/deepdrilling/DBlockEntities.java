package com.deepdrilling;

import com.deepdrilling.blockentities.BlankModuleBE;
import com.deepdrilling.blockentities.CollectorModuleBE;
import com.deepdrilling.blockentities.drillcore.DrillCoreBE;
import com.deepdrilling.blockentities.drillcore.DrillCoreRenderer;
import com.deepdrilling.blockentities.drillhead.DDrillHeads;
import com.deepdrilling.blockentities.overclock.OverclockModuleBE;
import com.deepdrilling.blockentities.overclock.OverclockModuleRenderer;
import com.deepdrilling.blockentities.sludgepump.SludgePumpModuleBE;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public class DBlockEntities {
    /**
     * for drill heads
     * @see com.deepdrilling.blockentities.drillhead.DDrillHeads
     */
    public static final BlockEntityEntry<DrillCoreBE> DRILL_CORE = DrillMod.REGISTRATE
            .blockEntity("deep_drill", DrillCoreBE::new)
            .visual(() -> OrientedRotatingVisual.of(DPartialModels.DRILL_CORE_SHAFT), false)
            .validBlocks(DBlocks.DRILL)
            .renderer(() -> DrillCoreRenderer::new)
            .register();

    public static final BlockEntityEntry<BlankModuleBE> BLANK_MODULE = DrillMod.REGISTRATE
            .blockEntity("blank_module", BlankModuleBE::new)
            .visual(() -> SingleAxisRotatingVisual::shaft)
            .validBlocks(DBlocks.BLANK_MODULE)
            .renderer(() -> ShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<CollectorModuleBE> COLLECTOR = DrillMod.REGISTRATE
            .blockEntity("collection_filter", CollectorModuleBE::new)
            .visual(() -> SingleAxisRotatingVisual::shaft)
            .validBlocks(DBlocks.COLLECTOR)
            .renderer(() -> ShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<OverclockModuleBE> DRILL_OVERCLOCK = DrillMod.REGISTRATE
            .blockEntity("drill_overclock", OverclockModuleBE::new)
            // full cog-with-shaft partial; the cogwheel blockstate model bakes empty in Flywheel
            .visual(() -> SingleAxisRotatingVisual.of(AllPartialModels.COGWHEEL), false)
            .validBlocks(DBlocks.DRILL_OVERCLOCK)
            .renderer(() -> OverclockModuleRenderer::new)
            .register();

    public static final BlockEntityEntry<SludgePumpModuleBE> SLUDGE_PUMP = DrillMod.REGISTRATE
            .blockEntity("sludge_pump", SludgePumpModuleBE::new)
            .visual(() -> SingleAxisRotatingVisual::shaft)
            .validBlocks(DBlocks.SLUDGE_PUMP)
            .renderer(() -> ShaftRenderer::new)
            .register();

    public static void init() {
        DrillMod.LOGGER.info("Registering block entities for " + DrillMod.NAME);
        DDrillHeads.init();
    }
}
