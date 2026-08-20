package com.deepdrilling;

import com.deepdrilling.worldgen.OreNodePiece;
import com.deepdrilling.worldgen.OreNodeStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DWorldgen {
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, DrillMod.MOD_ID);
    public static final DeferredHolder<StructureType<?>, StructureType<OreNodeStructure>> ORE_NODE_STRUCTURE =
            STRUCTURE_TYPES.register("ore_node", () -> () -> OreNodeStructure.CODEC);

    private static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, DrillMod.MOD_ID);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> ORE_NODE_PIECE =
            STRUCTURE_PIECES.register("ore_node", () -> OreNodePiece::new);

    public static void register(IEventBus modEventBus) {
        STRUCTURE_TYPES.register(modEventBus);
        STRUCTURE_PIECES.register(modEventBus);
    }
}
