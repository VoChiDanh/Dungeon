---
title: Getting Started
description: Requirements, installation, and creating your first dungeon arena.
vi_url: /vi/getting-started.html
---

## Requirements

| Dependency | Version | Required |
|---|---|---|
| **Java** | 21 or newer (built with Java 25) | Yes |
| **Paper** | `1.21+` / `26.3+` | Yes |
| **Vault** | 1.7.1+ | Optional (Economy rewards & entry fees) |
| **MythicMobs** | 5.14+ | Optional (`MYTHICMOBS`, `MYTHIC_ITEM`, `MYTHIC:<id>`) |
| **PlaceholderAPI** | 2.11.7+ | Optional (`%dungeon_*%`, `%dungeontop_*%`, `PLACEHOLDER` req) |
| **MMOItems / MythicLib** | 6.10+ / 1.7+ | Optional (`MMOITEM` rewards) |
| **WorldEdit / FAWE** | 7.3+ | Optional (only for `.schem`; `.nbt` needs no plugin) |
| **Multiverse-Inventories** | v4 or v5 | Optional (auto-links cloned `WORLD_BASED` worlds) |

## Installation

1. Download `Dungeon-27.1.0.jar` from GitHub Releases.
2. Place it into your server's `plugins/` folder.
3. Start the server once to generate `plugins/Dungeon/config.yml`, `languages/`, and default `arenas/` (`zombie_crypt.yml`, `catacomb_schematic.yml`).
4. Run `/dungeon` in-game to browse arenas or `/dungeonadmin editor` to configure them.

> **Migrating from SinceDungeon?** Place your old `dungeons/*.yml` inside `plugins/SinceDungeon/dungeons/` and run `/dungeonadmin import sincedungeon` to convert them automatically into `plugins/Dungeon/arenas/`.
