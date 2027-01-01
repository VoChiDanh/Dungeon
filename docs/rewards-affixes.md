---
title: Rewards & Affixes
description: Time-tiered rewards, RouletteGUI, RewardSessionGUI, and Mythic+ Affixes.
vi_url: /vi/rewards-affixes.html
---

## Tiered Reward Pool

```yaml
rewards:
  solo-tiers:
    300: 3   # <= 300s clear -> 3 rolls
    600: 2
    1200: 1
  party-tiers:
    240: 3
    500: 2
    1000: 1
  pool:
    diamonds:
      type: "ITEM"
      value: "DIAMOND:3-8"
      chance: 50.0
      name: "<yellow>Shiny Diamonds</yellow>"
    lance:
      type: "MMOITEM"
      value: "SWORD:SILVER_LANCE:1"
      chance: 10.0
      name: "<aqua>Silver Lance</aqua>"
    cash:
      type: "COMMAND"
      value: "eco give %player% 1000"
      chance: 100.0
      name: "<green>$1,000</green>"
```

- When `roulette.enabled: true` in `config.yml`, players get an animated **RouletteGUI** spin for each roll.
- When `roulette.enabled: false`, players open **RewardSessionGUI** (Mystery Chests); any unclaimed chests are auto-claimed if the GUI is closed early.
- `party.reward-share-mode` controls whether `EQUAL` (all members) or `LEADER_ONLY` receives pool rolls.

### Supported Reward `type` Values
`ITEM`, `VANILLA_ITEM`, `MMOITEM`, `MYTHIC_ITEM`, `EXP`, `VAULT`, `COMMAND`, `LIFE_ITEM`, `COOLDOWN_RESET`, `COOLDOWN_REDUCE`, plus any custom `RewardProvider`.

## Mythic+ Affixes

Attach affixes to an arena in `arenas/<id>.yml`:

```yaml
affixes:
  - "VOLCANIC"
  - "VAMPIRIC"
```

- `VOLCANIC`: Chance on mob hit to spawn warning flame particles and detonate after `delay-ticks`.
- `VAMPIRIC`: Mobs heal `heal-percentage` of damage dealt to players.
- Custom affixes can be registered via `DungeonAPI.getAffixRegistry()`.
