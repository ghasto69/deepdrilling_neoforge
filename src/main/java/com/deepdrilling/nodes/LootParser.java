package com.deepdrilling.nodes;

import com.deepdrilling.DrillMod;
import com.deepdrilling.mixin.CompositeEntryBaseAccessor;
import com.deepdrilling.mixin.LootItemAccessor;
import com.deepdrilling.mixin.LootPoolAccessor;
import com.deepdrilling.mixin.LootTableAccessor;
import com.deepdrilling.network.NodeLootPayload;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Inspired by <a href="https://github.com/fzzyhmstrs/EMI_loot/blob/master/src/main/java/fzzyhmstrs/emi_loot/parser/LootTableParser.java#L42">EMI Loot's</a> system
 */
public class LootParser {
    public static Map<Block, LootEntry> knownTables = ImmutableMap.of();
    public static boolean hasLoaded = false;

    public static void invalidate() {
        knownTables = ImmutableMap.of();
        hasLoaded = false;
    }

    // SERVER SIDE LOADING
    public static void parseOreNodes(MinecraftServer server, Map<Block, OreNode> nodes) {
        ImmutableMap.Builder<Block, LootEntry> builder = ImmutableMap.builder();
        for (Map.Entry<Block, OreNode> entry : nodes.entrySet()) {
            builder.put(entry.getKey(), parseOreNode(server, entry.getValue()));
        }
        knownTables = builder.build();
        hasLoaded = true;
    }

    private static LootEntry parseOreNode(MinecraftServer server, OreNode node) {
        return new LootEntry(
                getItems(server, node.earthTable),
                getItems(server, node.commonTable),
                getItems(server, node.rareTable)
        );
    }

    private static Set<Item> getItems(MinecraftServer server, String tableName) {
        Set<Item> items = new HashSet<>();
        LootTable table = OreNode.getTable(server, tableName);
        if (table != LootTable.EMPTY) {
            parseTable(table, items);
        } else {
            DrillMod.LOGGER.warn("Couldn't find loot table {}", tableName);
        }
        return items;
    }

    private static void parseTable(LootTable table, Set<Item> items) {
        for (LootPool pool : ((LootTableAccessor) table).deepdrilling$getPools()) {
            for (LootPoolEntryContainer entry : ((LootPoolAccessor) pool).deepdrilling$getEntries()) {
                parseEntry(entry, items);
            }
        }
    }

    // todo: probably missing numerous variants, but it works Good Enough for now
    private static void parseEntry(LootPoolEntryContainer entry, Set<Item> items) {
        if (entry instanceof LootItem lootItem) {
            items.add(((LootItemAccessor) lootItem).deepdrilling$getItem().value());
        } else if (entry instanceof CompositeEntryBase compositeEntry) {
            for (LootPoolEntryContainer child : ((CompositeEntryBaseAccessor) compositeEntry).deepdrilling$getChildren()) {
                parseEntry(child, items);
            }
        }
    }

    // SERVER -> CLIENT SYNCING
    public static void sendToPlayer(ServerPlayer player) {
        if (!hasLoaded) {
            DrillMod.LOGGER.info("Tried to send unloaded node loot to player! Generating now");
            parseOreNodes(player.server, OreNodes.getNodeMap());
        }
        PacketDistributor.sendToPlayer(player, new NodeLootPayload(knownTables));
    }

    // CLIENT <- SERVER SYNCING
    public static void receiveFromServer(Map<Block, LootEntry> tables) {
        knownTables = ImmutableMap.copyOf(tables);
        hasLoaded = true;
    }

    public record LootEntry(Set<Item> earth, Set<Item> common, Set<Item> rare) {}
}
