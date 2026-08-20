package com.deepdrilling;

import com.deepdrilling.blocks.BlankModuleBlock;
import com.deepdrilling.blocks.CollectorModuleBlock;
import com.deepdrilling.blocks.DrillCore;
import com.deepdrilling.blocks.OreNodeBlock;
import com.deepdrilling.blocks.OverclockModuleBlock;
import com.deepdrilling.blocks.SludgePumpModuleBlock;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Blockstates, models, recipes, loot tables and tags are shipped as static JSONs
 * (ported from the 1.20.1 datagen output) instead of being generated.
 *
 * @see com.deepdrilling.blockentities.drillhead.DDrillHeads
 */
public class DBlocks {
	public static final BlockEntry<DrillCore> DRILL = DrillMod.REGISTRATE
			.block("drill_core", DrillCore::new)
			.initialProperties(SharedProperties::stone)
			.properties(BlockBehaviour.Properties::noOcclusion)
			.transform(DStress.setImpact(16))
			.item()
			.build()
			.register();

	public static final BlockEntry<BlankModuleBlock> BLANK_MODULE = DrillMod.REGISTRATE
			.block("blank_module", BlankModuleBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(BlockBehaviour.Properties::noOcclusion)
			.item()
			.build()
			.register();

	public static final BlockEntry<CollectorModuleBlock> COLLECTOR = DrillMod.REGISTRATE
			.block("collection_filter", CollectorModuleBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(BlockBehaviour.Properties::noOcclusion)
			.transform(DStress.setImpact(2))
			.item()
			.build()
			.register();

	public static final BlockEntry<OverclockModuleBlock> DRILL_OVERCLOCK = DrillMod.REGISTRATE
			.block("drill_overclock", OverclockModuleBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(BlockBehaviour.Properties::noOcclusion)
			.transform(DStress.setImpact(8))
			.item()
			.build()
			.register();

	public static final BlockEntry<SludgePumpModuleBlock> SLUDGE_PUMP = DrillMod.REGISTRATE
			.block("sludge_pump", SludgePumpModuleBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(BlockBehaviour.Properties::noOcclusion)
			.transform(DStress.setImpact(4))
			.item()
			.build()
			.register();

	public static final BlockEntry<OreNodeBlock>

	CRIMSITE_NODE = DrillMod.REGISTRATE
			.block("crimsite_node", OreNodeBlock::new)
			.initialProperties(() -> Blocks.BEDROCK)
			.item()
			.build()
			.register(),
	ASURINE_NODE = DrillMod.REGISTRATE
			.block("asurine_node", OreNodeBlock::new)
			.initialProperties(() -> Blocks.BEDROCK)
			.item()
			.build()
			.register(),
	OCHRUM_NODE = DrillMod.REGISTRATE
			.block("ochrum_node", OreNodeBlock::new)
			.initialProperties(() -> Blocks.BEDROCK)
			.item()
			.build()
			.register(),
	VERIDIUM_NODE = DrillMod.REGISTRATE
			.block("veridium_node", OreNodeBlock::new)
			.initialProperties(() -> Blocks.BEDROCK)
			.item()
			.build()
			.register();

	public static void init() {
		DrillMod.LOGGER.info("Registering blocks for " + DrillMod.NAME);
	}
}
