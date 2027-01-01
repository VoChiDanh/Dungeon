---
title: Developer API
description: Complete Java API reference for extending Dungeon with custom providers, actions, affixes, and events.
vi_url: /vi/developer-api.html
---

Entry point: `net.danh.dungeon.api.DungeonAPI` (add `Dungeon` as `compileOnly` dependency).

## Quick Control & Manager Access

```java
// Join / Quit / Force Stop
DungeonAPI.joinDungeon(player, "shadow_crypt");
DungeonAPI.joinDungeon(player, "private_map", true); // allowPrivate
DungeonAPI.quitDungeon(player);
DungeonAPI.forceStopDungeon(player.getUniqueId());

// Status & Safe Delivery
boolean playing = DungeonAPI.isPlaying(player);
Optional<DungeonSession> session = DungeonAPI.getPlayerSession(player.getUniqueId());
DungeonAPI.giveItemSafely(player, itemStack);
String version = DungeonAPI.getPluginVersion();

// Managers
ArenaManager arenas = DungeonAPI.getArenaManager();
DungeonSessionManager sessions = DungeonAPI.getSessionManager();
LivesManager lives = DungeonAPI.getLivesManager();
TopManager top = DungeonAPI.getTopManager();
CooldownManager cooldowns = DungeonAPI.getCooldownManager();
HologramManager holograms = DungeonAPI.getHologramManager();
PartyManager parties = DungeonAPI.getPartyManager();
```

## Extension Registries

| Registry / Method | Interface | Purpose |
|---|---|---|
| `DungeonAPI.getStageActionRegistry()` | `StageActionProvider` | Register custom Stage Actions (auto-appears in `ActionTypePickerGUI`). |
| `DungeonAPI.getMobProviderRegistry()` | `MobProvider` | Register custom mob spawners. |
| `DungeonAPI.getRewardProviderRegistry()` | `RewardProvider` | Register custom reward types. |
| `DungeonAPI.getRequirementRegistry()` | `RequirementProvider` | Register custom entry requirements. |
| `DungeonAPI.getWaveConditionRegistry()` | `WaveConditionProvider` | Register custom wave completion conditions. |
| `DungeonAPI.getAffixRegistry()` | `AffixProvider` | Register custom Mythic+ affixes. |
| `DungeonAPI.getItemProviderRegistry()` | `CustomItemProvider` | Register custom item-data prefixes (works in `LOOT_CHEST`, `GIVE_ITEM`, drops). |
| `DungeonAPI.setPartyProvider(...)` | `PartyProvider` | Replace the built-in party system. |

## Events (`net.danh.dungeon.api.event.*`)

| Event | Description |
|---|---|
| `DungeonStartEvent` | Fired before a session starts (cancellable). |
| `DungeonEndEvent` | Fired when a session ends (`VICTORY`, `DEFEAT`, `CLEANUP`). |
| `DungeonStageCompleteEvent` | Fired when a `DungeonStage` completes. |
| `DungeonWaveStartEvent` | Fired when a wave starts. |
| `DungeonWaveCompleteEvent` | Fired when a wave completes. |
| `DungeonMobSpawnEvent` | Fired when a mob spawns (cancellable). |
| `DungeonPlayerJoinEvent` | Fired when a player joins a session (cancellable). |
| `DungeonPlayerLeaveEvent` | Fired when a player leaves a session. |
| `DungeonPlayerDeathEvent` | Fired when a player dies inside a session. |
| `DungeonRewardDistributeEvent` | Fired before rewards are distributed (cancellable). |
