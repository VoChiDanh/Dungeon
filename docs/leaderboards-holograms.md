---
title: Leaderboards & Holograms
description: SQLite/MySQL leaderboards, 4-tab TopGUI, Speedrun Ranks, and native TextDisplay holograms.
vi_url: /vi/leaderboards-holograms.html
---

## Leaderboard Categories

`TopGUI` (`/dungeon top <arena>`) provides 4 switchable category tabs with pagination:
1. `FASTEST_TIME` (`fastest`) — Fastest solo or team clears (includes Speedrun Rank `S`/`A`/`B`).
2. `PARTY_FASTEST_TIME` (`partyfastest`) — Fastest clears with `party_size > 1`.
3. `MOST_KILLS` (`kills`) — Highest dungeon mob kill counts.
4. `MOST_CLEARS` (`clears`) — Most dungeon completions.

Players with `dungeon.top.ignore` are excluded from leaderboard recording.

## Native `TextDisplay` Holograms

No external hologram plugin (like DecentHolograms) is required.
- Create: `/dungeonadmin hologram create <arena> <fastest|partyfastest|kills|clears>`
- Move: `/dungeonadmin hologram move <hologram_id>`
- Delete: `/dungeonadmin hologram delete <hologram_id>`

Holograms persist in `plugins/Dungeon/data/holograms.yml` and refresh asynchronously every `hologram-leaderboard.update-interval-seconds`.

## Hologram Drops

When `hologram-drops.enabled: true`, Boss custom drops display floating item names directly above the dropped item entity.
