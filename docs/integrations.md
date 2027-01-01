---
title: Integrations & Hooks
description: Optional plugin integrations supported out of the box.
vi_url: /vi/integrations.html
---

## PlaceholderAPI

- **Dungeon Expansion (`dungeon`)**:
  - `%dungeon_lives%`, `%dungeon_max_lives%`
  - `%dungeon_lives_regen_amount%`, `%dungeon_lives_regen_interval%`, `%dungeon_lives_time_to_regen%`
  - `%dungeon_cooldown_<arena>%`
- **Top Expansion (`dungeontop`)**:
  - `%dungeontop_<fastest|partyfastest|kills|clears>_<arena>_<rank>_<name|value>%`
- **Condition & Command Support**: Use `PLACEHOLDER` requirements and PAPI placeholders inside `COMMAND` rewards and `commands.on-start/on-finish/on-first-finish`.

## MythicMobs

- `MYTHICMOBS` mob provider (`MYTHIC_WAVE`, `RANDOM_WAVE`, and `MYTHIC:<id>` in `BOSS_BATTLE`, `CONTROL_ZONE`, `DEFEND_CORE`, `ESCORT_NPC`).
- `MYTHIC_ITEM` reward & requirement provider, plus `MYTHIC_ITEM:<id>:<amount>` in `LOOT_CHEST`, `GIVE_ITEM`, and `BOSS_BATTLE` custom drops.

## Vault, MMOItems, WorldEdit/FAWE, Multiverse-Inventories & Discord

- **Vault**: Economy rewards (`VAULT`) and entry fee requirements (`VAULT`).
- **MMOItems / MythicLib**: `MMOITEM` rewards (`TYPE:ID:AMOUNT`).
- **WorldEdit / FAWE**: `.schem` / `.schematic` pasting via `WorldEditStructureAdapter`.
- **Multiverse-Inventories (v4 & v5)**: Automatically links cloned `dungeon_inst_*` worlds to the template world's inventory group and cleans them up afterward.
- **Discord Webhooks**: Asynchronous embed notifications on victory configured in `config.yml` under `webhooks:`.
