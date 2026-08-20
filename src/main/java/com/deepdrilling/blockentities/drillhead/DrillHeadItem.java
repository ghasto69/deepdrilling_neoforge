package com.deepdrilling.blockentities.drillhead;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Enchantability (unbreaking, efficiency, fortune, mending) is granted through the vanilla
 * {@code minecraft:enchantable/*} item tags shipped as data.
 */
public class DrillHeadItem extends BlockItem {
    public DrillHeadItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 10;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }
}
