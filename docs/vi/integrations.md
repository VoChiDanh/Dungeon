---
title: Tích hợp Plugin (Hooks)
description: Các tích hợp plugin mở rộng được hỗ trợ sẵn.
en_url: /integrations.html
---

## PlaceholderAPI

- **Dungeon Expansion (`dungeon`)**:
  - `%dungeon_lives%`, `%dungeon_max_lives%`
  - `%dungeon_lives_regen_amount%`, `%dungeon_lives_regen_interval%`, `%dungeon_lives_time_to_regen%`
  - `%dungeon_cooldown_<arena>%`
- **Top Expansion (`dungeontop`)**:
  - `%dungeontop_<fastest|partyfastest|kills|clears>_<arena>_<rank>_<name|value>%`
- **Hỗ trợ Điều kiện & Lệnh**: Hỗ trợ điều kiện `PLACEHOLDER` khi vào cửa và PAPI trong `COMMAND` rewards cũng như `commands.on-start/on-finish/on-first-finish`.

## MythicMobs

- `MYTHICMOBS` mob provider (`MYTHIC_WAVE`, `RANDOM_WAVE`, và `MYTHIC:<id>` trong `BOSS_BATTLE`, `CONTROL_ZONE`, `DEFEND_CORE`, `ESCORT_NPC`).
- `MYTHIC_ITEM` reward & requirement provider, cùng `MYTHIC_ITEM:<id>:<amount>` trong `LOOT_CHEST`, `GIVE_ITEM` và `BOSS_BATTLE` custom drops.

## Vault, MMOItems, WorldEdit/FAWE, Multiverse-Inventories & Discord

- **Vault**: Phần thưởng tiền (`VAULT`) và phí vào cửa (`VAULT`).
- **MMOItems / MythicLib**: Phần thưởng `MMOITEM` (`TYPE:ID:AMOUNT`).
- **WorldEdit / FAWE**: Dán file `.schem` / `.schematic` qua `WorldEditStructureAdapter`.
- **Multiverse-Inventories (v4 & v5)**: Tự động gắn world tạm `dungeon_inst_*` vào group của world gốc và dọn dẹp khi kết thúc.
- **Discord Webhooks**: Gửi embed thông báo bất đồng bộ khi hoàn thành dungeon (cấu hình trong `config.yml` tại `webhooks:`).
