---
title: Lives & Cooldowns
description: Global persistent lives pool, regeneration, Soul Crystals, revive, and cooldown tickets.
vi_url: /vi/lives-cooldowns.html
---

## Global Lives System

Player lives are stored in the configured database (`dungeon_player_lives`) and cached in memory while online.
- Automatic regeneration restores `regen-amount` every `regen-interval-seconds` up to `max-lives`.
- Per-arena settings:
  - `required-lives-to-join`
  - `lives-deducted-per-death`
  - `lives-deducted-on-leave` / `lives-deducted-on-fail` / `lives-deducted-on-clear`
  - `out-of-lives-action`: `SPECTATE`, `KICK`, or `FAIL`.

## Soul Crystals & Reviving

- Right-click a **Soul Crystal** (`LIFE_ITEM`) outside or inside to restore `+1` life.
- Use `/dungeon revive <player>` inside a dungeon to revive a spectating teammate (consumes 1 Soul Crystal).
- Give via `/dungeonadmin givelifeitem <player> [amount] [-s]`.

## Cooldowns & Tickets

- Cooldowns are persisted in `dungeon_cooldowns` (SQLite & MySQL).
- `cooldown-on-leave: true` applies cooldown even on early leave, disconnect, or defeat.
- **Cooldown Reset Ticket** (`COOLDOWN_RESET`) clears all dungeon cooldowns on right-click.
- **Cooldown Reduce Ticket** (`COOLDOWN_REDUCE`) reduces all active cooldowns by N seconds on right-click.
