---
title: Commands
description: All Player, Party, and Admin commands in Dungeon.
vi_url: /vi/commands.html
---

Root command names and aliases are configurable in `config.yml` under `commands:`.

## Player Commands (`/dungeon`, `/dg`, `/inst`)

| Command | Description |
|---|---|
| `/dungeon` / `list` / `gui` | Open the Dungeon browser GUI. |
| `/dungeon join <id>` | Join or queue for a public dungeon (admins can join private maps). |
| `/dungeon join <id> <target>` | *(Admin/Console)* Send a target player into a dungeon. |
| `/dungeon leave` | Leave your current dungeon session. |
| `/dungeon lives` | Display your current lives, max lives, and next regen timer. |
| `/dungeon revive <player>` | Revive a spectating teammate using a Soul Crystal. |
| `/dungeon top <id>` | Open the 4-tab Leaderboard GUI for an arena. |
| `/dungeon lang <en\|vi\|zh\|auto>` | Override your personal display language. |
| `/dungeon party <subcommand>` | Built-in party subcommands (same as `/party`). |

## Party Commands (`/party`, `/p`, `/pt`)

Available when `commands.standalone-party-enabled: true` (and always accessible via `/dungeon party ...`).

| Command | Description |
|---|---|
| `/party create` | Create a new party. |
| `/party invite <player>` | Invite an online player. |
| `/party accept` | Accept a pending invite. |
| `/party kick <player>` | Kick a member (leader only). |
| `/party leave` | Leave your current party. |
| `/party promote <player>` | Transfer party leadership. |
| `/party disband` | Disband the party (leader only). |
| `/party info` / `list` | View party leader and members. |
| `/party chat <message>` | Send a private party chat message. |

## Admin Commands (`/dungeonadmin`, `/dgadmin`, `/dga`)

Requires `dungeon.admin`.

| Command | Description |
|---|---|
| `/dungeonadmin` / `editor` | Open the In-Game Arena Editor GUI. |
| `/dungeonadmin create <id> [mode]` | Create a new arena (`WORLD_BASED` or `SCHEMATIC_BASED`). |
| `/dungeonadmin delete <id>` | Delete an arena permanently. |
| `/dungeonadmin reload` | Reload configs, languages, arenas, and holograms. |
| `/dungeonadmin studio <id>` | Teleport to the `.nbt` schematic editing studio. |
| `/dungeonadmin savestudio <id>` | Save the studio area to `schematics/<id>.nbt`. |
| `/dungeonadmin stage insert <arena> <pos>` | Insert an empty stage at `<pos>` and shift later stages up. |
| `/dungeonadmin spectate <player>` | Spectate a player inside an active dungeon. |
| `/dungeonadmin getkey <key_id> [amount]` | Give yourself a Dungeon Key item. |
| `/dungeonadmin top reset <arena>` | Reset all leaderboard records for an arena. |
| `/dungeonadmin top resetplayer <player> [arena]` | Reset leaderboard stats for a player. |
| `/dungeonadmin lives <player> <add\|reduce\|set\|addmax\|setregenamount\|setregeninterval\|resetregen\|check> [amount] [-s]` | Manage player lives and regeneration (`-s` = silent). |
| `/dungeonadmin givelifeitem <player> [amount] [-s]` | Give Soul Crystal(s) (`-s` = silent). |
| `/dungeonadmin resetcooldown <player> [arena]` | Reset cooldown for one or all arenas. |
| `/dungeonadmin cooldown <check\|reset\|resetall\|reduce> <player> [arena\|seconds]` | Inspect, reset, or reduce player cooldowns. |
| `/dungeonadmin givecooldownitem <reset\|reduce> <player> [amount] [seconds]` | Give Cooldown Reset or Reduce tickets. |
| `/dungeonadmin hologram create <arena> <fastest\|partyfastest\|kills\|clears>` | Spawn a native `TextDisplay` leaderboard hologram. |
| `/dungeonadmin hologram move <id>` | Move an existing hologram to your location. |
| `/dungeonadmin hologram delete <id>` | Delete a hologram. |
| `/dungeonadmin import sincedungeon` | Import all `SinceDungeon/dungeons/*.yml` into `Dungeon/arenas/`. |
