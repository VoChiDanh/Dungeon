---
title: Arena Files
description: Complete YAML schema for plugins/Dungeon/arenas/<id>.yml.
vi_url: /vi/arena-files.html
---

Each arena is stored in `plugins/Dungeon/arenas/<id>.yml`.

## Top-Level Keys

```yaml
id: "shadow_catacomb"
display-name: "<gradient:#aa00aa:#ff55ff>Shadow Catacomb</gradient>"
description:
  - "<gray>Survive the darkness...</gray>"
icon: "WITHER_SKELETON_SKULL"
instance-mode: "SCHEMATIC_BASED"   # WORLD_BASED | SCHEMATIC_BASED
schematic-file: "shadow_catacomb.nbt"
world-template: ""                 # Optional template world folder for WORLD_BASED cloning
enabled: true
public: true                       # If false, only admins with dungeon.admin can see/join
affixes:
  - "VOLCANIC"
  - "VAMPIRIC"
```

## `settings`

```yaml
settings:
  min-players: 1
  max-players: 4
  time-limit-seconds: 300
  lives-per-player: 3
  cooldown-seconds: 60
  required-lives-to-join: 1
  lives-deducted-per-death: 1
  lives-deducted-on-leave: 0
  lives-deducted-on-fail: 0
  lives-deducted-on-clear: 0
  death-action: "RESPAWN"          # RESPAWN | SPECTATE | FAIL
  out-of-lives-action: "SPECTATE"  # SPECTATE | KICK | FAIL
  kick-delay-after-finish: 10
  force-daylight-and-clear-weather: true
  randomize-stages: false          # Shuffles middle stages (2..N-1) each run
  cooldown-on-leave: false
  commands:
    on-start:
      - "lp user %player% permission set dungeon.in_game true"
    on-finish:
      - "lp user %player% permission unset dungeon.in_game"
    on-first-finish:
      - "eco give %player% 5000"
```

## `rules`

```yaml
rules:
  allow-block-break: false
  allow-block-place: false
  allow-pvp: false
  keep-inventory-on-death: true
  allow-hunger: true
  save-and-restore-inventory: false
  block-ender-pearls: true
  prevent-item-dropping: true
  clear-mob-drops: true
```

## `requirements`

Built-in providers: `ITEM`, `PERMISSION`, `VAULT`, `MYTHIC_ITEM`, `PLACEHOLDER`.

```yaml
requirements:
  perm:
    provider: "PERMISSION"
    permission: "dungeon.access.catacomb"
  level_check:
    provider: "PLACEHOLDER"
    check: "%player_level%;>=;10"
    message: "<red>You need Level 10+ to enter!</red>"
```

Supported `PLACEHOLDER` operators: `>=`, `<=`, `>`, `<`, `==`, `!=`, `equals`, `contains`.

## Progression: `stages:` vs `waves:`

- **`stages:`** (recommended): Multi-action stages supporting all **23 Stage Actions**, `chance`, `randomize-stages`, `BRANCHING_PATH`, and `JUMP_STAGE`.
- **`waves:`** (backward-compatible): Classic numbered waves with `KILL_ALL`, `SURVIVE_TIME`, `REACH_LOCATION` conditions and `gates:`.
