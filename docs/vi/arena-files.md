---
title: Cấu trúc Arena YAML
description: Toàn bộ cấu trúc file plugins/Dungeon/arenas/<id>.yml.
en_url: /arena-files.html
---

Mỗi dungeon được lưu tại `plugins/Dungeon/arenas/<id>.yml`.

## Thiết lập cấp cao

```yaml
id: "shadow_catacomb"
display-name: "<gradient:#aa00aa:#ff55ff>Shadow Catacomb</gradient>"
description:
  - "<gray>Sống sót qua bóng tối...</gray>"
icon: "WITHER_SKELETON_SKULL"
instance-mode: "SCHEMATIC_BASED"   # WORLD_BASED | SCHEMATIC_BASED
schematic-file: "shadow_catacomb.nbt"
world-template: ""                 # Tên thư mục world mẫu nếu dùng WORLD_BASED clone
enabled: true
public: true                       # Nếu false, chỉ admin có dungeon.admin mới thấy và vào được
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
  randomize-stages: false          # Xáo trộn các stage giữa (2..N-1) mỗi lần chơi
  cooldown-on-leave: false
  commands:
    on-start:
      - "lp user %player% permission set dungeon.in_game true"
    on-finish:
      - "lp user %player% permission unset dungeon.in_game"
    on-first-finish:
      - "eco give %player% 5000"
```

## `rules` & `requirements`

- `rules`: `allow-block-break`, `allow-block-place`, `allow-pvp`, `keep-inventory-on-death`, `allow-hunger`, `save-and-restore-inventory`, `block-ender-pearls`, `prevent-item-dropping`, `clear-mob-drops`.
- `requirements`: Hỗ trợ `ITEM`, `PERMISSION`, `VAULT`, `MYTHIC_ITEM`, `PLACEHOLDER` (toán tử `>=`, `<=`, `>`, `<`, `==`, `!=`, `equals`, `contains`).

## Tiến trình: `stages:` và `waves:`

- **`stages:`** *(khuyên dùng)*: Mỗi stage chứa nhiều **Actions** chạy song song (đủ **23 Stage Actions**), hỗ trợ `chance`, `randomize-stages`, `BRANCHING_PATH`, `JUMP_STAGE`.
- **`waves:`** *(tương thích ngược)*: Các wave đánh số truyền thống với 3 điều kiện (`KILL_ALL`, `SURVIVE_TIME`, `REACH_LOCATION`) và `gates:`.
