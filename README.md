# Create: Deep Drilling — NeoForge 1.21.1

Port of [Create: Deep Drilling](https://github.com/BeeIsYou/deepdrilling) (by BeeIsYou, MIT) from
Minecraft 1.20.1 Forge/Fabric + Create 0.5.1 to **NeoForge 1.21.1 + Create 6.0.x**.

An addon for Create, adding powerful drills that extract ores from deep within the earth.

## Requirements

| Dependency | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Create | 6.0.4+ |
| Ponder | 1.0.46+ (pulled in by Create) |
| Flywheel | 1.0.x (pulled in by Create) |
| JEI | optional, 19.x |

## Building

```
./gradlew build          # jar lands in build/libs/
./gradlew runClient      # dev client
./gradlew runServer      # dev server
```

Requires Java 21.

## Notable changes vs. the 1.20.1 original

- **Fixed the chunk save/rollback bug** ([upstream issue #26](https://github.com/BeeIsYou/deepdrilling/issues/26)):
  chunks containing drills could fail to save (rolling back terrain, chests, and machines near the
  drill), especially on servers with interval-based saving (C2ME "enhanced" saves, pre-1.18 save
  behaviour). Root cause: module/drill block entities scanned the level for neighbors from
  `invalidate()`, which Create also calls **during chunk unload** — mutating the chunk's
  block-entity map while `LevelChunk.clearAllBlockEntities()` iterates it. The resulting
  `ConcurrentModificationException` aborted the chunk save. The port replaces every eager neighbor
  scan on the removal/unload path with a dirty flag; the drill core re-scans its modules on its next
  normal tick, and neighbor lookups never force-load chunks anymore. Machine state (collector
  inventory, sludge tank, drilling progress) now also calls `setChanged()` when it mutates, so
  interval-based savers always see those chunks as dirty.
- Drill head durability/enchantments are stored as **data components** on the item
  (`minecraft:damage`, `minecraft:unbreakable`, `minecraft:enchantments`), so vanilla tooling
  (durability bar, enchantment glint, anvil) works out of the box. Enchantability is granted via the
  vanilla `minecraft:enchantable/*` item tags instead of a mixin.
- Loot-table introspection for JEI uses accessor mixins against the 1.21 record-based loot tables;
  the server→client loot sync uses a NeoForge custom payload instead of a `ClientPacketListener`
  mixin.
- Instanced rendering ported from Flywheel 0.6 instances to Flywheel 1.0 visuals
  (`OrientedRotatingVisual` / `SingleAxisRotatingVisual`).
- Ponder scenes ported to the standalone Ponder library plugin API.
- Datagen was dropped; all assets/data ship as static JSONs converted to the 1.21 formats
  (singular `recipe`/`loot_table`/`advancement` folders, `id`-based result stacks, Create 6
  `sequenced_assembly`/`mixing` schemas, `neoforge:single` fluid ingredients).

## License

MIT, same as the original mod.
