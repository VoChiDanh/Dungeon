# 🏰 Dungeon

> A powerful, fully-featured Dungeon system plugin for **Paper 1.21+** servers — wave-based combat, party system, leaderboards, schematic instancing, and a rich developer API.

---

## ✨ Features

| Category | Highlights |
|---|---|
| **Instance Engines** | `WORLD_BASED` (dedicated world per session) & `SCHEMATIC_BASED` (grid-plot paste via Paper Structure API) |
| **Wave System** | Multi-wave dungeons with configurable mobs, spawner points, delays, and three completion conditions |
| **Party System** | Group play with invite/kick/chat, configurable size, and per-player mob scaling |
| **Gates** | In-dungeon barrier blocks that unlock automatically at a specified wave |
| **Requirements** | Per-arena entry requirements (item, permission) — fully extensible via API |
| **Rewards** | Configurable per-arena rewards (EXP, Vault money, items, commands) — extensible via API |
| **Leaderboard** | Per-arena top records stored in SQLite (HikariCP) with TTL cache and in-game GUI |
| **Speedrun Ranks** | Automatic S/A/B rating based on time-remaining ratio |
| **Cooldowns** | Per-arena player cooldowns, resettable by admins |
| **i18n** | Per-player language detection (en, vi); add any locale by dropping a file into `languages/` |
| **Adventure API** | 100% MiniMessage — gradients, hover text, full RGB everywhere |
| **GUI Editor** | In-game inventory GUI to create, configure, and manage arenas without touching YAML |
| **Developer API** | Register custom mob providers, reward types, requirements, and wave conditions |

---

## 🛠️ Requirements

| Requirement | Version |
|---|---|
| **Java** | 21 or newer (compiled with Java 25 toolchain) |
| **Paper** | Build `26.3.x`+ (API version `26.3`) |
| **Vault** *(optional)* | 1.7.1+ — enables economy rewards |
| **MythicMobs** *(optional)* | 5.14+ — enables `MYTHIC` mob provider |

---

## 📦 Installation

1. Download `Dungeon-<version>.jar` from the releases page.
2. Drop it into your server's `plugins/` folder.
3. Start or restart the server — default configs are generated automatically.
4. (Optional) Install **Vault** and an economy provider, or **MythicMobs**, before starting.

---

## ⚙️ Configuration

### `config.yml` — Core Settings

```yaml
general:
  debug-mode: false

language:
  default: "en"
  per-player-language: true   # auto-detect from client locale

schematic-instance:
  shared-world-name: "dungeon_instances_world"
  grid-spacing: 2000

gameplay:
  default-lives: 3
  countdown-seconds: 10

party:
  max-members: 4
  invite-timeout-seconds: 60
  mob-scaling-enabled: true
  mob-scaling-per-player: 0.5

speedrun:
  ranks:
    s:
      min-remaining-ratio: 0.60
    a:
      min-remaining-ratio: 0.30
    b: {}   # fallback rank

leaderboard:
  max-entries: 10
  cache-ttl-seconds: 60

database:
  file: "dungeon_leaderboard.db"
```

### Arena Files — `plugins/Dungeon/arenas/<id>.yml`

Each arena is a standalone YAML file. Below is an annotated example:

```yaml
id: "shadow_catacomb"
display-name: "<gradient:#aa00aa:#ff55ff>Shadow Catacomb</gradient>"
description:
  - "<gray>Survive the darkness...</gray>"
icon: "WITHER_SKELETON_SKULL"
instance-mode: "SCHEMATIC_BASED"   # or WORLD_BASED
schematic-file: "shadow_catacomb.nbt"
enabled: true

settings:
  min-players: 1
  max-players: 4
  time-limit-seconds: 300
  lives-per-player: 3
  cooldown-seconds: 60

# For SCHEMATIC_BASED — offsets relative to the schematic origin
relative-locations:
  lobby:
    dx: 0.0
    dy: 1.0
    dz: -5.0
    yaw: 0.0
    pitch: 0.0
  start:
    dx: 0.0
    dy: 1.0
    dz: 0.0

# For WORLD_BASED — absolute coordinates
# locations:
#   lobby:
#     world: "dungeon_world"
#     x: 100.5
#     y: 64.0
#     z: 200.5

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

gates:
  gate_boss:
    open-at-wave: 2
    closed-material: "IRON_BARS"
    relative-blocks:
      1:
        dx: 0.0
        dy: 1.0
        dz: 6.0
      2:
        dx: 0.0
        dy: 2.0
        dz: 6.0

waves:
  1:
    display-name: "<yellow>Wave 1: Skeletal Vanguard</yellow>"
    delay-seconds: 5
    condition:
      type: "KILL_ALL"       # KILL_ALL | SURVIVE_TIME | REACH_LOCATION
    relative-spawners:
      1:
        dx: -4.0
        dy: 1.0
        dz: 4.0
    mobs:
      1:
        provider: "VANILLA"  # VANILLA | MYTHIC (requires MythicMobs)
        type: "WITHER_SKELETON"
        name: "<gray>Shadow Warrior</gray>"
        amount: 4
        health: 30.0
        damage: 5.0
        speed: 0.25
        equipment:
          weapon:
            type: "STONE_SWORD"

requirements:
  perm:
    provider: "PERMISSION"
    permission: "dungeon.access.catacomb"

rewards:
  exp:
    provider: "EXP"
    amount: 1000
  money:
    provider: "VAULT"
    amount: 500.0
  command:
    provider: "COMMAND"
    command: "give %player% diamond 1"
```

#### Wave Condition Types

| Type | Description | Extra Keys |
|---|---|---|
| `KILL_ALL` | Complete when all mobs are dead | — |
| `SURVIVE_TIME` | Complete after surviving N seconds | `survive-time-seconds` |
| `REACH_LOCATION` | Complete when a player enters a radius | `objective-relative-location`, `objective-radius` |

---

## 💬 Commands

### Player — `/dungeon`

| Sub-command | Description |
|---|---|
| *(none)* | Opens the dungeon list GUI |
| `join <id>` | Join (or queue for) a dungeon |
| `leave` | Leave the current session |
| `list` / `gui` | Open the dungeon browser GUI |
| `top <id>` | View the leaderboard for an arena |
| `party create` | Create a new party |
| `party invite <player>` | Invite a player to your party |
| `party accept` | Accept a pending invite |
| `party kick <player>` | Kick a member from your party |
| `party leave` | Leave your current party |
| `party info` | Show party members and status |
| `party chat <message>` | Send a message to party members only |
| `lang <code>` | Override your display language (`en`, `vi`, `auto`) |

### Admin — `/dungeonadmin`

| Sub-command | Description |
|---|---|
| *(none)* | Opens the Arena Editor GUI |
| `editor` | Opens the Arena Editor GUI |
| `create <id> [mode]` | Create a new arena (`WORLD_BASED` / `SCHEMATIC_BASED`) |
| `delete <id>` | Delete an arena permanently |
| `reload` | Reload all configs, messages, and arenas |
| `studio <id>` | Teleport to the schematic editing studio for an arena |
| `savestudio <id>` | Save the studio area as the arena's schematic |
| `resetcooldown <player> [arena]` | Reset a player's cooldown (all arenas if `arena` is omitted) |

---

## 🔐 Permissions

| Permission | Default | Description |
|---|---|---|
| `dungeon.use` | `true` (all players) | Access `/dungeon` commands and join dungeons |
| `dungeon.admin` | `op` | Access `/dungeonadmin` and the editor GUI |

---

## 🌍 Localisation

Language bundles live in `plugins/Dungeon/languages/<code>/messages.yml`.  
Out-of-the-box locales: **English (`en`)**, **Vietnamese (`vi`)**.

**Adding a new language:**
1. Create `plugins/Dungeon/languages/<code>/messages.yml`.
2. Copy and translate all keys from `en/messages.yml`.
3. Run `/dungeonadmin reload` — the language is available immediately.

When `per-player-language: true`, each player receives messages in their Minecraft client locale automatically. Players can also override it with `/dungeon lang <code>`.

---

## 🧩 Instance Modes

### `WORLD_BASED`
Each dungeon session runs in a **dedicated world**. Locations are absolute. Best for large, hand-built dungeon worlds that do not need to be instanced per-party.

### `SCHEMATIC_BASED`
The plugin pastes an NBT schematic onto a **grid cell** inside a shared void world (`dungeon_instances_world`). Every party gets its own private copy. Relative offsets in the arena YAML are automatically resolved per cell.

**Studio workflow:**
```
/dungeonadmin studio <id>    → teleport to your editing cell
(build / decorate)
/dungeonadmin savestudio <id> → save cell to <id>.nbt
```

---

## 🔌 Developer API

Add the plugin as a `compileOnly` dependency and use `DungeonAPI` as your entry point.

```java
// Get the arena manager
ArenaManager arenas = DungeonAPI.getArenaManager();

// Get a player's active session
Optional<DungeonSession> session = DungeonAPI.getPlayerSession(uuid);

// Register a custom mob provider
DungeonAPI.getMobProviderRegistry().register("MY_MOB", new MyMobProvider());

// Register a custom reward type
DungeonAPI.getRewardProviderRegistry().register("MY_REWARD", new MyRewardProvider());

// Register a custom entry requirement
DungeonAPI.getRequirementRegistry().register("MY_REQ", new MyRequirementProvider());

// Register a custom wave completion condition
DungeonAPI.getWaveConditionRegistry().register("MY_CONDITION", new MyConditionProvider());
```

### Available API Events

| Event | Fired When |
|---|---|
| `DungeonStartEvent` | A dungeon session begins |
| `DungeonEndEvent` | A session ends (victory or defeat) |
| `DungeonWaveStartEvent` | A new wave starts |
| `DungeonWaveCompleteEvent` | A wave is completed |
| `DungeonMobSpawnEvent` | A mob is spawned by the system (cancellable) |
| `DungeonPlayerJoinEvent` | A player joins a session (cancellable) |
| `DungeonPlayerLeaveEvent` | A player leaves a session |
| `DungeonPlayerDeathEvent` | A player dies inside a session |
| `DungeonRewardDistributeEvent` | Rewards are about to be distributed (cancellable) |

---

## 🏗️ Building from Source

```bash
git clone <repo-url>
cd Dungeon
./gradlew shadowJar
# Output: build/libs/Dungeon-<version>.jar
```

> **Requirements:** JDK 21+, internet access (first build downloads Paper dev bundle).

**Run a local test server:**
```bash
./gradlew runServer
```

---

## 📁 Project Structure

```
src/main/java/net/danh/dungeon/
├── Dungeon.java              # Plugin entry point
├── api/                      # Public API (events, registries, DungeonAPI)
├── command/                  # Paper Brigadier commands
├── config/                   # Config & language management
├── constant/                 # Internal constants
├── cooldown/                 # Per-player cooldown manager
├── database/                 # SQLite leaderboard (HikariCP, async)
├── gui/                      # Inventory GUIs (player + admin editor)
├── hook/                     # Optional plugin hooks (Vault, MythicMobs)
├── instance/                 # Instance engines (World / Schematic / Grid)
├── listener/                 # Bukkit event listeners
├── manager/                  # Arena, Session, Editor managers
├── model/                    # Data models (Arena, Wave, Party, Session…)
├── party/                    # Party system
├── provider/                 # Built-in providers (mob, reward, requirement, condition)
├── snapshot/                 # Player inventory snapshot (save & restore)
├── util/                     # Utilities (ComponentUtil, ItemBuilder, SoundUtil…)
└── world/                    # World folder resolution & version detection
```

---

## 📄 License

This project is provided as-is. Contact the author for licensing terms.

---

*Built with ❤️ using [Paper](https://papermc.io/) · [Adventure](https://docs.advntr.net/) · [HikariCP](https://github.com/brettwooldridge/HikariCP)*
