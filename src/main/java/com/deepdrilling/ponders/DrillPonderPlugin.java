package com.deepdrilling.ponders;

import com.deepdrilling.DBlocks;
import com.deepdrilling.DrillMod;
import com.deepdrilling.blockentities.drillhead.DDrillHeads;
import com.deepdrilling.blocks.DrillHeadBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class DrillPonderPlugin implements PonderPlugin {
    public static final ResourceLocation DRILLING = DrillMod.id("drilling");

    @Override
    public String getModId() {
        return DrillMod.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);

        List<BlockEntry<? extends DrillHeadBlock>> drills = new ArrayList<>(DDrillHeads.knownDrillHeads);
        for (BlockEntry<? extends DrillHeadBlock> drill : drills) {
            HELPER.forComponents(drill)
                    .addStoryBoard("drill/drilling", DrillingScenes::drillBasics);
        }
        HELPER.forComponents(DBlocks.DRILL)
                .addStoryBoard("drill/drilling", DrillingScenes::drillBasics)
                .addStoryBoard("drill/modules", DrillingScenes::drillModules);
        HELPER.forComponents(DBlocks.BLANK_MODULE, DBlocks.COLLECTOR, DBlocks.DRILL_OVERCLOCK, DBlocks.SLUDGE_PUMP)
                .addStoryBoard("drill/modules", DrillingScenes::drillModules);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        PonderTagRegistrationHelper<ItemProviderEntry<?, ?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);

        helper.registerTag(DRILLING)
                .addToIndex()
                .item(DDrillHeads.ANDESITE.get(), true, false)
                .title("Deep Drilling")
                .description("Components related to extracting resources from deep within the earth")
                .register();

        HELPER.addToTag(DRILLING)
                .add(DBlocks.DRILL)
                .add(DBlocks.BLANK_MODULE)
                .add(DBlocks.COLLECTOR)
                .add(DBlocks.DRILL_OVERCLOCK)
                .add(DBlocks.SLUDGE_PUMP)
                .add(DBlocks.ASURINE_NODE)
                .add(DBlocks.CRIMSITE_NODE)
                .add(DBlocks.OCHRUM_NODE)
                .add(DBlocks.VERIDIUM_NODE);
        DDrillHeads.knownDrillHeads.forEach(head -> HELPER.addToTag(DRILLING).add(head));
    }
}
