---
title: Cấu hình (config.yml)
description: Tài liệu chi tiết từng mục trong plugins/Dungeon/config.yml.
en_url: /configuration.html
---

## `general`

```yaml
general:
  debug-mode: false
  regenerate-default-templates: false
```

- `regenerate-default-templates`: Mặc định `false` — các arena mẫu chỉ được tạo ở lần cài đầu tiên khi thư mục `arenas/` chưa tồn tại.

## `commands`

```yaml
commands:
  dungeon: "dungeon"
  dungeon-aliases:
    - "dg"
    - "inst"
  admin: "dungeonadmin"
  admin-aliases:
    - "dgadmin"
    - "dga"
  standalone-party-enabled: true
  party: "party"
  party-aliases:
    - "p"
    - "pt"
```

- Đặt `standalone-party-enabled: false` nếu server đã có plugin khác dùng `/party` (như MMOCore). Người chơi vẫn dùng được `/dungeon party ...`.

## `language`

```yaml
language:
  default: "en"
  per-player-language: true
```

- Hỗ trợ sẵn: `en`, `vi`, `zh`.

## `schematic-instance`

```yaml
schematic-instance:
  shared-world-name: "dungeon_instances_world"
  grid-spacing: 2000
  studio-origin:
    x: 500000.0
    y: 64.0
    z: 500000.0
```

## `gameplay` & `lives`

```yaml
gameplay:
  default-lives: 3
  countdown-seconds: 10
  block-commands: true
  block-teleport-commands: false
  allowed-commands:
    - "/dungeon"
    - "/dg"
    - "/party"
  kick-countdown:
    display-type: "ACTIONBAR"   # ACTIONBAR | TITLE | CHAT | NONE

lives:
  default-max-lives: 3
  default-start-lives: 3
  regen-interval-seconds: 3600
  regen-amount: 1
```

## `party` & `speedrun`

```yaml
party:
  max-members: 4
  invite-timeout-seconds: 60
  allow-friendly-fire: false
  max-join-distance: 50.0
  reward-share-mode: "EQUAL"    # EQUAL | LEADER_ONLY
  mob-scaling-enabled: true
  mob-scaling-per-player: 0.5

speedrun:
  ranks:
    s:
      min-remaining-ratio: 0.60
      label: "<gradient:#ffd700:#ffaa00><bold>S</bold></gradient>"
    a:
      min-remaining-ratio: 0.30
      label: "<green><bold>A</bold></green>"
    b:
      label: "<aqua><bold>B</bold></aqua>"
```

## `database` & `leaderboard`

```yaml
leaderboard:
  max-entries: 10
  cache-ttl-seconds: 60
  date-format: "yyyy-MM-dd HH:mm"
  top-awarded-to: "ALL_MEMBERS" # ALL_MEMBERS | LEADER_ONLY

database:
  type: "sqlite"                # sqlite | mysql
  file: "dungeon_leaderboard.db"
  host: "localhost"
  port: 3306
  database: "dungeon"
  username: "root"
  password: ""
  pool:
    maximum-pool-size: 5
    minimum-idle: 1
    idle-timeout-ms: 30000
    max-lifetime-ms: 60000
    connection-timeout-ms: 10000
```

## `roulette`, `reward-gui`, `affixes-settings`, `hologram-leaderboard`, `webhooks`, `bossbar`

```yaml
roulette:
  enabled: true
  title: "<gold><bold>Reward Spin</bold></gold>"
  border-material: "BLACK_STAINED_GLASS_PANE"
  pointer-material: "HOPPER"
  sounds:
    tick: "block.note_block.hat"
    finish: "entity.player.levelup"

reward-gui:
  title: "<gold><bold>Dungeon Rewards</bold></gold>"
  claim-sound: "entity.player.levelup"

affixes-settings:
  volcanic:
    damage: 10.0
    radius: 3.0
    delay-ticks: 40
    chance: 0.25
  vampiric:
    heal-percentage: 0.5

hologram-leaderboard:
  update-interval-seconds: 300
  view-range: 64.0
  header: "<gradient:#ffd700:#ffaa00><bold>TOP <category> - <arena></bold></gradient>"
  line-format: "<yellow>#<rank></yellow> <white><name></white> <gray>-</gray> <aqua><value></aqua>"

hologram-drops:
  enabled: true

webhooks:
  enabled: false
  url: ""
  embed-title: "Dungeon Cleared!"
  embed-color: 5814783
  embed-description: "Map: **%dungeon%**\nTime: **%time%**\nRank: **%rank%**\nPlayers: **%players%**"

bossbar:
  format: "<gradient:#ffaa00:#ff5555><arena></gradient> <gray>| Wave <wave>/<total_waves> | <time>s | Mobs: <mobs></gray>"
```
