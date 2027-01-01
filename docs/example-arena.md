---
title: Example Arena
description: Complete annotated arena YAML using stages, boss phases, key doors, affixes, and tiered roulette rewards.
vi_url: /vi/example-arena.html
---

Save as `plugins/Dungeon/arenas/shadow_crypt.yml`:

```yaml
id: "shadow_crypt"
display-name: "<gradient:#aa00aa:#ff55ff>Shadow Crypt</gradient>"
description:
  - "<gray>Conquer the Lich King in the depths.</gray>"
icon: "WITHER_SKELETON_SKULL"
instance-mode: "SCHEMATIC_BASED"
schematic-file: "shadow_crypt.nbt"
enabled: true
public: true

affixes:
  - "VOLCANIC"
  - "VAMPIRIC"

settings:
  min-players: 1
  max-players: 4
  time-limit-seconds: 600
  lives-per-player: 3
  cooldown-seconds: 1800
  required-lives-to-join: 1
  lives-deducted-per-death: 1
  out-of-lives-action: "SPECTATE"
  kick-delay-after-finish: 15
  force-daylight-and-clear-weather: true

relative-locations:
  lobby:
    dx: 0.0
    dy: 1.0
    dz: -5.0
  start:
    dx: 0.0
    dy: 1.0
    dz: 0.0

rules:
  allow-block-break: false
  allow-block-place: false
  allow-pvp: false
  keep-inventory-on-death: true
  block-ender-pearls: true
  prevent-item-dropping: true
  clear-mob-drops: true

rewards:
  solo-tiers:
    300: 3
    600: 2
  party-tiers:
    240: 3
    480: 2
  pool:
    diamonds:
      type: "ITEM"
      value: "DIAMOND:3-8"
      chance: 60.0
      name: "<aqua>Shiny Diamonds</aqua>"
    crystal:
      type: "LIFE_ITEM"
      value: "1"
      chance: 20.0
      name: "<light_purple>Soul Crystal</light_purple>"

stages:
  1:
    chance: 100.0
    actions:
      enter:
        type: "REACH_LOCATION"
        target: "0,1,8"
        radius: 3.0
        start_message: "<yellow>Advance into the crypt!"
  2:
    chance: 100.0
    actions:
      guards:
        type: "SPAWN_WAVE"
        mob: "WITHER_SKELETON"
        amount: 5
        scale_with_party: true
        locations:
          - "-4,1,12"
          - "4,1,12"
  3:
    chance: 100.0
    actions:
      key_chest:
        type: "LOOT_CHEST"
        location: "6,1,14"
        items:
          13: "KEY:crypt_key:1"
      gate:
        type: "UNLOCK_DOOR"
        key_id: "crypt_key"
        trigger: "0,1,18"
        corner1: "-1,1,18"
        corner2: "1,4,18"
  4:
    chance: 100.0
    actions:
      boss:
        type: "BOSS_BATTLE"
        location: "0,1,28"
        mob: "WITHER_SKELETON"
        custom_name: "<dark_red><bold>Lich King</bold></dark_red>"
        base_health: 500.0
        scale_health_per_player: 150.0
        enrage_time: 120
        custom_drops:
          - "DIAMOND:2-4"
```
