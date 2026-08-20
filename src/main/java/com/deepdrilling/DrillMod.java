package com.deepdrilling;

import com.deepdrilling.blockentities.drillhead.DDrillHeads;
import com.deepdrilling.network.NodeLootPayload;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DrillMod.MOD_ID)
public class DrillMod {
    public static final String MOD_ID = "deepdrilling";
    public static final String NAME = "Deep Drilling";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            // our tab's DisplayItemsGenerator supplies all contents; without this, Registrate
            // ALSO inserts every item through BuildCreativeModeTabContentsEvent -> duplicate crash
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null)
            .setTooltipModifierFactory(item -> new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                    .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
                    .andThen(TooltipModifier.mapNull(DrillHeadTooltips.create(item))));

    public DrillMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("{} initializing on NeoForge!", NAME);

        REGISTRATE.registerEventListeners(modEventBus);

        DrillCreativeTab.register(modEventBus);
        DBlocks.init();
        DItems.init();
        DFluids.init();
        DBlockEntities.init();
        DDrillHeads.registerBlockEntity();
        DWorldgen.register(modEventBus);

        modEventBus.addListener(DrillMod::registerCapabilities);
        modEventBus.addListener(DrillMod::registerPayloads);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            DrillModClient.onCtor(modEventBus);
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DBlockEntities.COLLECTOR.get(),
                (be, side) -> new InvWrapper(be));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DBlockEntities.SLUDGE_PUMP.get(),
                (be, side) -> be.tank);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(NodeLootPayload.TYPE, NodeLootPayload.STREAM_CODEC, NodeLootPayload::handle);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
