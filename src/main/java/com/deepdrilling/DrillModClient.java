package com.deepdrilling;

import com.deepdrilling.blockentities.drillhead.DDrillHeads;
import com.deepdrilling.ponders.DrillPonderPlugin;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.bus.api.IEventBus;

public class DrillModClient {
    public static void onCtor(IEventBus modEventBus) {
        DrillMod.LOGGER.info("Client initialization!");
        DPartialModels.init();
        PonderIndex.addPlugin(new DrillPonderPlugin());
        DDrillHeads.init();
    }
}
