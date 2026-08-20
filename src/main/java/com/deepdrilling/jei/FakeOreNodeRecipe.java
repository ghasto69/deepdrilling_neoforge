package com.deepdrilling.jei;

import com.deepdrilling.DrillMod;
import com.deepdrilling.nodes.LootParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Display-only entry for the JEI ore node category; not a real crafting recipe.
 */
public class FakeOreNodeRecipe {
    public final ItemStack nodeBlock;
    public final LootParser.LootEntry lootEntry;

    public FakeOreNodeRecipe(Block nodeBlock, LootParser.LootEntry lootEntry) {
        this.nodeBlock = nodeBlock.asItem().getDefaultInstance();
        this.lootEntry = lootEntry;
    }

    public static final mezz.jei.api.recipe.RecipeType<FakeOreNodeRecipe> RECIPE_TYPE =
            mezz.jei.api.recipe.RecipeType.create(DrillMod.MOD_ID, "fake_ore_node_recipe", FakeOreNodeRecipe.class);
}
