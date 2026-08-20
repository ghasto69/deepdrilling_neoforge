package com.deepdrilling.blocks;

import com.deepdrilling.DBlockEntities;
import com.deepdrilling.blockentities.CollectorModuleBE;
import com.simibubi.create.AllItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CollectorModuleBlock extends ModuleBlock<CollectorModuleBE> {
    public CollectorModuleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        // let the wrench (and other items) act through their own interaction
        if (AllItems.WRENCH.isIn(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        withBlockEntityDo(level, pos, collector -> collector.givePlayerItems(player, level));

        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;

        withBlockEntityDo(level, pos, collector -> collector.givePlayerItems(player, level));

        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<CollectorModuleBE> getBlockEntityClass() {
        return CollectorModuleBE.class;
    }

    @Override
    public BlockEntityType<? extends CollectorModuleBE> getBlockEntityType() {
        return DBlockEntities.COLLECTOR.get();
    }
}
