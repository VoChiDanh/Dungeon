---
layout: home
title: Dungeon Wiki
subtitle: Modern, extensible Paper 1.21+ dungeon system with instanced worlds, zero-dependency .nbt & WorldEdit .schem schematics, 23 stage actions, Mythic+ affixes, roulette rewards, native TextDisplay holograms, and an open Developer API.
vi_url: /vi/
---

## Highlights

| Feature | Summary |
|---|---|
| **Dual Instance Engines** | `WORLD_BASED` (template world cloning per session + Multiverse-Inventories v4/v5) & `SCHEMATIC_BASED` (zero-dependency Paper `.nbt` via in-game Studio or `.schem` via WorldEdit/FAWE). |
| **Stage & Wave Progression** | Backward-compatible `waves:` **and** full `stages:` engine with **23 built-in actions**, roguelike `randomize-stages`, `BRANCHING_PATH`, `JUMP_STAGE`, and per-action `time_limit`/`time_penalty`. |
| **Lives & Revive** | Global persistent lives pool with timed regeneration, Soul Crystals (`LIFE_ITEM`), `/dungeon revive <player>`, and `SPECTATE` / `KICK` / `FAIL` rules. |
| **Rewards & Roulette** | `solo-tiers` / `party-tiers`, weighted `pool`, animated `RouletteGUI` spin or `RewardSessionGUI` (auto-claim on close), plus `LootChestGUI`. |
| **Leaderboards & Speedrun** | SQLite & MySQL (HikariCP), 4 categories (`FASTEST_TIME`, `PARTY_FASTEST_TIME`, `MOST_KILLS`, `MOST_CLEARS`), S/A/B Speedrun Ranks, and native `TextDisplay` holograms. |
| **100% In-Game Editor** | Edit arenas, waves, stages, all 23 actions, or any YAML leaf path directly in-game via `AdvancedYamlEditorGUI`. |
| **Multi-Language (i18n)** | Built-in `en`, `vi`, and `zh` bundles with automatic client-locale detection and `/dungeon lang <code>`. |

## Read In This Order

1. [Getting Started](getting-started.html) — Requirements, installation, and your first dungeon.
2. [Configuration](configuration.html) — Full `config.yml` reference.
3. [Commands](commands.html) & [Permissions](permissions.html) — Player, Party, and Admin commands.
4. [Arena Files](arena-files.html) & [Stage Actions (23)](stage-actions.html) — Build dungeons with waves or stages.
5. [Rewards & Affixes](rewards-affixes.html) — Tiered pools, Roulette, and Mythic+ affixes.
6. [World & Schematic](world-schematic.html) & [In-Game Editor](editor.html) — Studio workflow and SinceDungeon importer.
7. [Developer API](developer-api.html) — Extend every subsystem with Java API registries & events.
