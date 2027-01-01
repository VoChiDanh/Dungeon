---
title: World & Schematic Setup
description: Configure WORLD_BASED cloning, zero-dependency .nbt Studio, WorldEdit .schem, and SinceDungeon import.
vi_url: /vi/world-schematic.html
---

## `WORLD_BASED` (Template World Cloning)

Set `instance-mode: "WORLD_BASED"` and `world-template: "MyTemplateWorld"` in `arenas/<id>.yml`.
- When a party starts, `WorldInstanceEngine` asynchronously clones `MyTemplateWorld` into `dungeon_inst_<session>` and registers it with **Multiverse-Inventories** (if installed).
- When the session ends, the temporary world is unloaded, removed from Multiverse-Inventories, and deleted from disk.
- On server startup, any leftover `dungeon_inst_*` folders from a crash are automatically cleaned up.

## `SCHEMATIC_BASED` (Zero-Dependency `.nbt` Studio)

1. Create an arena: `/dungeonadmin create catacomb SCHEMATIC_BASED`
2. Enter the studio: `/dungeonadmin studio catacomb`
3. Build your dungeon around the center Gold Block Origin `(500000, 64, 500000)`.
4. Save schematic: `/dungeonadmin savestudio catacomb` → writes `plugins/Dungeon/schematics/catacomb.nbt`.

## Using WorldEdit / FAWE `.schem` Files

If you already have `.schem` or `.schematic` files:
1. Drop the file into `plugins/Dungeon/schematics/my_map.schem`.
2. Set `schematic-file: "my_map.schem"` in `arenas/my_map.yml`.
3. `WorldEditStructureAdapter` automatically uses WorldEdit/FAWE for `.schem` files while keeping `PaperStructureAdapter` for `.nbt` files.

## Migrating from SinceDungeon

1. Copy your old files into `plugins/SinceDungeon/dungeons/`.
2. Run `/dungeonadmin import sincedungeon`.
3. All dungeons are converted into `plugins/Dungeon/arenas/` and reloaded automatically.
