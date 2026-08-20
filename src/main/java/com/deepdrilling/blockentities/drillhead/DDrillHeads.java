package com.deepdrilling.blockentities.drillhead;

import com.deepdrilling.DStress;
import com.deepdrilling.DrillHeadStats;
import com.deepdrilling.DrillMod;
import com.deepdrilling.blocks.DrillHeadBlock;
import com.simibubi.create.foundation.data.CreateBlockEntityBuilder;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;

public class DDrillHeads {
    public static final List<BlockEntry<DrillHeadBlock>> knownDrillHeads = new ArrayList<>();

    // only this stuff should need to be touched
    public static final BlockEntry<DrillHeadBlock> ANDESITE, BRASS, COPPER;
    static {
        ANDESITE = createDrillHead("andesite_drill_head",
                100, 4, 1, 1.5, 1, 0.5);
        BRASS = createDrillHead("brass_drill_head",
                500, 8, 0.8, 0, 1.5, 1.5);
        COPPER = createDrillHead("copper_drill_head",
                200, 4, 0.5, 2, 0, 0);
    }

    public static BlockEntityEntry<DrillHeadBE> DRILL_HEAD_BE;
    public static BlockEntry<DrillHeadBlock> createDrillHead(String blockID,
                                                             double durability, double stress, double miningTimeModifier,
                                                             double earthWeight, double commonWeight, double rareWeight) {
        BlockEntry<DrillHeadBlock> block = DrillMod.REGISTRATE
                .block(blockID, DrillHeadBlock::new)
                .initialProperties(SharedProperties::stone)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .transform(DStress.setImpact(stress))
                .transform(DrillHeadStats.setDurability(durability))
                .transform(DrillHeadStats.setSpeedModifier(miningTimeModifier))
                .transform(DrillHeadStats.setLootWeightMultiplier(earthWeight, commonWeight, rareWeight))
                .item(DrillHeadItem::new)
                .properties(p -> p.durability((int) durability))
                .build()
                .register();
        knownDrillHeads.add(block);
        return block;
    }

    public static void registerBlockEntity() {
        CreateBlockEntityBuilder<DrillHeadBE, CreateRegistrate> builder = DrillMod.REGISTRATE
                .blockEntity("drill_head", DrillHeadBE::new)
                .visual(() -> DrillHeadVisual::new, false);

        for (BlockEntry<DrillHeadBlock> drillHeadBlock : knownDrillHeads) {
            builder.validBlocks(drillHeadBlock);
        }

        DRILL_HEAD_BE = builder.renderer(() -> DrillHeadRenderer::new)
                .register();
    }

    public static void init() {
        DrillMod.LOGGER.info("Registered {} drill heads", knownDrillHeads.size());
    }
}
