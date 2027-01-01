---
title: Stage Actions (23 loại)
description: Tài liệu chi tiết cả 23 Stage Actions tích hợp sẵn.
en_url: /stage-actions.html
---

Mỗi stage trong `stages:` có thể chứa một hoặc nhiều action dưới mục `actions:`. Tất cả action trong cùng một stage chạy song song và chuyển sang stage kế tiếp khi toàn bộ hoàn tất.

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
        start_message: "<yellow>Di chuyển vào khu vực trung tâm!"
```

### Trường tùy chọn dùng chung
- `time_limit`: Số giây tối đa cho action (`-1` để tắt).
- `time_penalty`: Số mạng bị trừ khi hết `time_limit`.
- `start_message`: Chuỗi hoặc danh sách chuỗi MiniMessage gửi khi action bắt đầu.

---

## Nhóm Chiến đấu & Boss

- **`SPAWN_WAVE`**: Spawn quái vanilla (`mob`, `amount`, `scale_with_party`, `custom_name`, `is_baby`, `attributes`, `equipment`, `locations`).
- **`MYTHIC_WAVE`**: Spawn quái/boss MythicMobs (`mob`, `amount`, `level`, `scale_with_party`, `locations`, `seal`).
- **`RANDOM_WAVE`**: Spawn hỗn hợp theo trọng số (`VANILLA:ZOMBIE:50`, `MYTHIC:SkeletonKing:20:1`).
- **`BOSS_BATTLE`**: Boss có BossBar (`bar_color`, `bar_style`), máu theo số người (`base_health`, `scale_health_per_player`), `phases` theo % máu (kèm `reinforcements` hỗ trợ `MYTHIC:<id>`), `enrage_time`, `custom_drops` (hỗ trợ hologram drops) và `seal`.

---

## Nhóm Di chuyển & Luồng chơi

| Loại | Key chính | Công dụng |
|---|---|---|
| `REACH_LOCATION` | `target`, `radius` | Hoàn thành khi có người chơi còn sống bước vào bán kính. |
| `TELEPORT` | `location`, `sound` | Dịch chuyển toàn bộ người chơi ngay lập tức. |
| `CHECKPOINT` | `location`, `radius`, `sound`, `particle` | Cập nhật điểm hồi sinh khi chết trong dungeon. |
| `JUMP_STAGE` | `target_stage` | Nhảy thẳng tới `target_stage`. |
| `BRANCHING_PATH` | `path_a_loc`, `path_b_loc`, `stage_a`, `stage_b`, `radius` | Cho phép người chơi chọn 1 trong 2 nhánh đường. |

---

## Nhóm Thế giới, Giải đố & Rương báu

| Loại | Key chính | Công dụng |
|---|---|---|
| `UNLOCK_DOOR` | `key_id`, `trigger`, `corner1`, `corner2`, `particle` | Chuột phải điểm kích hoạt với Dungeon Key (`NONE` nếu không cần khóa) để mở cổng. |
| `BREAK_WALL` | `trigger`, `corner1`, `corner2` | Đập khối kích hoạt để phá hủy vùng tường chắn. |
| `LEVER_PUZZLE` | `levers`, `fail_time_penalty` | Gạt cần gạt đúng thứ tự; gạt sai sẽ trừ thời gian dungeon. |
| `LOOT_CHEST` | `location`, `per_player`, `required_key`, `items` | Rương vật phẩm (`DIAMOND:3`, `KEY:gate_key:1`, `MYTHIC_ITEM:id:1`, `LIFE_ITEM:1`). |

---

## Nhóm Khu vực, Bẫy, Hộ tống & Hội thoại

| Loại | Key chính | Công dụng |
|---|---|---|
| `CONTROL_ZONE` | `center`, `start_radius`, `end_radius`, `required_time`, `mob`, `mob_interval` | Giữ vùng vòng tròn thu hẹp dần và chống quái tấn công. |
| `DAMAGE_ZONE` | `location`, `radius`, `damage`, `duration`, `particle` | Vùng gây sát thương theo chu kỳ. |
| `PROJECTILE_TRAP` | `location`, `direction`, `projectile_type`, `interval`, `speed`, `duration` | Bắn đạn bẫy theo hướng chỉ định. |
| `DEFEND_CORE` | `location`, `core_type`, `core_name`, `core_health`, `duration`, `attacker_mob` | Bảo vệ Lõi đến hết giờ; thua nếu Lõi bị phá. |
| `ESCORT_NPC` | `entity_type`, `custom_name`, `max_health`, `start_location`, `target_location`, `speed`, `success_radius`, `attacker_mob` | Hộ tống NPC di chuyển tới đích an toàn. |
| `NPC_INTERACTION` | `entity_type`, `custom_name`, `npc_location`, `dialogue_lines`, `message_scope`, `required_item`, `reward_item` | Tương tác NPC lấy thoại, nộp/nhận vật phẩm. |
| `CINEMATIC_DIALOGUE` | `frames` (`"<ticks>;<title>;<subtitle>;<chat>;<sound>"`) | Phát chuỗi hội thoại kèm Title/Subtitle/Âm thanh. |
| `BUFF` | `effect_type`, `duration`, `amplifier` | Cấp hiệu ứng Potion cho người chơi còn sống. |
| `GIVE_ITEM` | `item_data`, `receive_message` | Trao vật phẩm (`DIAMOND:1`, `KEY:id:1`, `MYTHIC_ITEM:id:1`, custom provider). |
| `PLAY_SOUND` | `sound_name` | Phát âm thanh Adventure cho cả đội. |
