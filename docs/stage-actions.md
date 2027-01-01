---
title: Stage Actions (23)
description: Complete reference for all 23 built-in Stage Actions.
vi_url: /vi/stage-actions.html
---

Every stage in `stages:` contains one or more actions under `actions:`. All actions in the same stage start together and complete when every action finishes.

```yaml
stages:
  1:
    chance: 100.0
    actions:
      arrival:
        type: "REACH_LOCATION"
        target: "10,64,10"
        radius: 3.0
        time_limit: -1
        time_penalty: 1
        start_message: "<yellow>Move to the center!"
```

### Common Optional Fields
- `time_limit`: Seconds before the action times out (`-1` disables).
- `time_penalty`: Lives deducted from participants on timeout.
- `start_message`: String or list of MiniMessage strings sent when the action starts.

---

## Combat & Boss Actions

### `SPAWN_WAVE`
```yaml
type: "SPAWN_WAVE"
mob: "ZOMBIE"
amount: 5
scale_with_party: true
custom_name: "<red>Crypt Guard"
is_baby: false
attributes:
  - "max_health:40"
equipment:
  - "HAND:IRON_SWORD"
locations:
  - "15,64,20"
```

### `MYTHIC_WAVE`
```yaml
type: "MYTHIC_WAVE"
mob: "LichKing"
amount: 1
level: 5
scale_with_party: false
locations:
  - "0,64,-50"
seal:
  enabled: true
  material: "BARRIER"
  regions:
    - corner1: "-2,64,-35"
      corner2: "2,67,-35"
```

### `RANDOM_WAVE`
```yaml
type: "RANDOM_WAVE"
amount: 8
scale_with_party: true
random_mobs:
  - "VANILLA:ZOMBIE:50"
  - "VANILLA:SKELETON:30"
  - "MYTHIC:SkeletonKing:20:1"
locations:
  - "0,64,0"
```

### `BOSS_BATTLE`
Spawns a boss (`VANILLA` or `MYTHIC:<id>`), BossBar, HP% phases, enrage timer, reinforcements, custom drops (with hologram drops), and optional seal.
```yaml
type: "BOSS_BATTLE"
location: "0,64,0"
mob: "WITHER_SKELETON"
custom_name: "<dark_red><bold>The Lich King</bold></dark_red>"
base_health: 500.0
scale_health_per_player: 150.0
bar_color: "RED"
bar_style: "SOLID"
enrage_time: 120
enrage_message: "<red><bold>The Boss is ENRAGED!</bold></red>"
enrage_attributes:
  - "attack_damage:20.0"
custom_drops:
  - "DIAMOND:1-3"
  - "MYTHIC_ITEM:LichCrown:1"
phases:
  50:
    message: "<yellow>The boss summons reinforcements!"
    reinforcements:
      mob: "MYTHIC:SkeletonMinion"
      amount: 3
```

---

## Movement & Flow Actions

| Type | Keys | Purpose |
|---|---|---|
| `REACH_LOCATION` | `target`, `radius` | Complete when any alive player enters radius. |
| `TELEPORT` | `location`, `sound` | Teleport all participants immediately. |
| `CHECKPOINT` | `location`, `radius`, `sound`, `particle` | Update session respawn checkpoint. |
| `JUMP_STAGE` | `target_stage` | Jump execution to `target_stage`. |
| `BRANCHING_PATH` | `path_a_loc`, `path_b_loc`, `stage_a`, `stage_b`, `radius` | Let players choose between two paths/stages. |

---

## World, Puzzle & Loot Actions

| Type | Keys | Purpose |
|---|---|---|
| `UNLOCK_DOOR` | `key_id`, `trigger`, `corner1`, `corner2`, `particle` | Right-click trigger with Dungeon Key (`NONE` for keyless) to clear region. |
| `BREAK_WALL` | `trigger`, `corner1`, `corner2` | Break trigger block to clear wall region. |
| `LEVER_PUZZLE` | `levers` (list), `fail_time_penalty` | Pull levers in exact order; wrong order deducts dungeon time. |
| `LOOT_CHEST` | `location`, `per_player`, `required_key`, `items` (`slot: data`) | Interactive treasure chest (`DIAMOND:3`, `KEY:gate_key:1`, `MYTHIC_ITEM:id:1`, `LIFE_ITEM:1`). |

---

## Zone, Hazard, Escort & Narrative Actions

| Type | Keys | Purpose |
|---|---|---|
| `CONTROL_ZONE` | `center`, `start_radius`, `end_radius`, `required_time`, `mob`, `mob_interval` | Hold shrinking particle zone while fighting attackers. |
| `DAMAGE_ZONE` | `location`, `radius`, `damage`, `duration`, `particle` | Periodic AoE damage hazard. |
| `PROJECTILE_TRAP` | `location`, `direction`, `projectile_type`, `interval`, `speed`, `duration` | Fires directional projectiles. |
| `DEFEND_CORE` | `location`, `core_type`, `core_name`, `core_health`, `duration`, `attacker_mob`, `attacker_amount`, `attacker_interval` | Protect core entity until timer completes; fails if core dies. |
| `ESCORT_NPC` | `entity_type`, `custom_name`, `max_health`, `start_location`, `target_location`, `speed`, `success_radius`, `attacker_mob`, `attacker_amount`, `attacker_interval` | Pathfind VIP to target while defending against attackers. |
| `NPC_INTERACTION` | `entity_type`, `custom_name`, `npc_location`, `dialogue_lines`, `message_scope`, `required_item`, `consume_required_item`, `reward_item`, `fail_on_npc_death` | Interactive NPC dialogue & item exchange. |
| `CINEMATIC_DIALOGUE` | `frames` (`"<ticks>;<title>;<subtitle>;<chat>;<sound>"`) | Plays timed title/chat/sound dialogue frames. |
| `BUFF` | `effect_type`, `duration`, `amplifier` | Applies potion effect to alive players. |
| `GIVE_ITEM` | `item_data`, `receive_message` | Gives item (`DIAMOND:1`, `KEY:id:1`, `MYTHIC_ITEM:id:1`, custom providers). |
| `PLAY_SOUND` | `sound_name` | Plays Adventure sound key to all participants. |
