package com.deepdrilling.network;

import com.deepdrilling.DrillMod;
import com.deepdrilling.nodes.LootParser;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public record NodeLootPayload(Map<Block, LootParser.LootEntry> tables) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<NodeLootPayload> TYPE = new CustomPacketPayload.Type<>(DrillMod.id("node_loot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NodeLootPayload> STREAM_CODEC =
            StreamCodec.of(NodeLootPayload::write, NodeLootPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, NodeLootPayload payload) {
        buf.writeVarInt(payload.tables.size());
        for (Map.Entry<Block, LootParser.LootEntry> entry : payload.tables.entrySet()) {
            buf.writeVarInt(BuiltInRegistries.BLOCK.getId(entry.getKey()));
            writeItems(buf, entry.getValue().earth());
            writeItems(buf, entry.getValue().common());
            writeItems(buf, entry.getValue().rare());
        }
    }

    private static void writeItems(RegistryFriendlyByteBuf buf, Set<Item> items) {
        buf.writeVarInt(items.size());
        items.stream().map(Item::getId).sorted().forEach(buf::writeVarInt);
    }

    private static NodeLootPayload read(RegistryFriendlyByteBuf buf) {
        int nodeCount = buf.readVarInt();
        ImmutableMap.Builder<Block, LootParser.LootEntry> builder = ImmutableMap.builder();
        for (int i = 0; i < nodeCount; i++) {
            Block block = BuiltInRegistries.BLOCK.byId(buf.readVarInt());
            builder.put(block, new LootParser.LootEntry(readItems(buf), readItems(buf), readItems(buf)));
        }
        return new NodeLootPayload(builder.build());
    }

    private static Set<Item> readItems(RegistryFriendlyByteBuf buf) {
        Set<Item> items = new HashSet<>();
        int itemCount = buf.readVarInt();
        for (int i = 0; i < itemCount; i++) {
            items.add(Item.byId(buf.readVarInt()));
        }
        return items;
    }

    public static void handle(NodeLootPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> LootParser.receiveFromServer(payload.tables()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
