---
title: Developer API
description: Tài liệu Java API đầy đủ để mở rộng Dungeon bằng custom providers, actions, affixes và events.
en_url: /developer-api.html
---

Điểm truy cập chính: `net.danh.dungeon.api.DungeonAPI` (khai báo `Dungeon` ở mức `compileOnly`).

## Điều khiển nhanh & Truy cập Managers

```java
// Cho vào / Rời / Dừng khẩn cấp
DungeonAPI.joinDungeon(player, "shadow_crypt");
DungeonAPI.joinDungeon(player, "private_map", true); // allowPrivate
DungeonAPI.quitDungeon(player);
DungeonAPI.forceStopDungeon(player.getUniqueId());

// Trạng thái & Trao item an toàn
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

## Các Registry mở rộng

| Registry / Method | Interface | Công dụng |
|---|---|---|
| `DungeonAPI.getStageActionRegistry()` | `StageActionProvider` | Đăng ký Stage Action mới (tự hiện trong `ActionTypePickerGUI`). |
| `DungeonAPI.getMobProviderRegistry()` | `MobProvider` | Đăng ký nguồn spawn quái tùy chỉnh. |
| `DungeonAPI.getRewardProviderRegistry()` | `RewardProvider` | Đăng ký loại phần thưởng mới. |
| `DungeonAPI.getRequirementRegistry()` | `RequirementProvider` | Đăng ký điều kiện vào cửa mới. |
| `DungeonAPI.getWaveConditionRegistry()` | `WaveConditionProvider` | Đăng ký điều kiện qua wave mới. |
| `DungeonAPI.getAffixRegistry()` | `AffixProvider` | Đăng ký Mythic+ affix mới. |
| `DungeonAPI.getItemProviderRegistry()` | `CustomItemProvider` | Đăng ký prefix item tùy chỉnh (`LOOT_CHEST`, `GIVE_ITEM`, drops). |
| `DungeonAPI.setPartyProvider(...)` | `PartyProvider` | Thay thế hệ thống party mặc định. |

## Sự kiện (`net.danh.dungeon.api.event.*`)

| Event | Mô tả |
|---|---|
| `DungeonStartEvent` | Bắn ra trước khi phiên dungeon bắt đầu (có thể hủy). |
| `DungeonEndEvent` | Bắn ra khi phiên dungeon kết thúc (`VICTORY`, `DEFEAT`, `CLEANUP`). |
| `DungeonStageCompleteEvent` | Bắn ra khi một `DungeonStage` hoàn tất. |
| `DungeonWaveStartEvent` | Bắn ra khi một Wave bắt đầu. |
| `DungeonWaveCompleteEvent` | Bắn ra khi một Wave hoàn tất. |
| `DungeonMobSpawnEvent` | Bắn ra khi quái được spawn (có thể hủy). |
| `DungeonPlayerJoinEvent` | Bắn ra khi người chơi tham gia (có thể hủy). |
| `DungeonPlayerLeaveEvent` | Bắn ra khi người chơi rời trận. |
| `DungeonPlayerDeathEvent` | Bắn ra khi người chơi chết trong dungeon. |
| `DungeonRewardDistributeEvent` | Bắn ra trước khi phát thưởng (có thể hủy). |
