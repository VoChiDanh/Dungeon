---
layout: home
title: Dungeon Wiki
subtitle: Hệ thống Dungeon hiện đại cho Paper 1.21+ với world instancing, schematic .nbt không cần plugin phụ & WorldEdit .schem, 23 stage actions, Mythic+ affixes, vòng quay roulette, hologram TextDisplay gốc và Developer API mở.
en_url: /
---

## Tính năng nổi bật

| Nhóm | Điểm nổi bật |
|---|---|
| **Instance Engines** | `WORLD_BASED` (clone template world riêng cho từng session + Multiverse-Inventories v4/v5) & `SCHEMATIC_BASED` (`.nbt` qua Studio tích hợp hoặc `.schem` qua WorldEdit/FAWE). |
| **Stages & Waves** | Hỗ trợ tương thích ngược `waves:` **và** engine `stages:` đầy đủ **23 built-in actions**, `randomize-stages`, `BRANCHING_PATH`, `JUMP_STAGE`, `time_limit` / `time_penalty`. |
| **Lives & Revive** | Kho mạng sống toàn cục có tự hồi phục, Tinh Thể Linh Hồn (`LIFE_ITEM`), `/dungeon revive <player>`, và cơ chế `SPECTATE` / `KICK` / `FAIL`. |
| **Rewards & Roulette** | `solo-tiers` / `party-tiers`, `pool` theo trọng số, `RouletteGUI` quay thưởng hoặc `RewardSessionGUI` (tự nhận khi đóng GUI), kèm `LootChestGUI`. |
| **BXH & Speedrun** | SQLite & MySQL (HikariCP), 4 bảng (`FASTEST_TIME`, `PARTY_FASTEST_TIME`, `MOST_KILLS`, `MOST_CLEARS`), hạng S/A/B, và Hologram `TextDisplay` gốc. |
| **100% In-Game Editor** | Chỉnh sửa arena, waves, stages, cả 23 actions, và mọi đường dẫn YAML bất kỳ trực tiếp trong game qua `AdvancedYamlEditorGUI`. |
| **Đa ngôn ngữ (i18n)** | Có sẵn `en`, `vi`, `zh`, tự động nhận diện ngôn ngữ client từng người chơi và hỗ trợ `/dungeon lang <code>`. |

## Thứ tự đọc đề xuất

1. [Bắt đầu nhanh](getting-started.html) — Yêu cầu hệ thống, cài đặt và tạo dungeon đầu tiên.
2. [Cấu hình (config.yml)](configuration.html) — Giải thích chi tiết toàn bộ `config.yml`.
3. [Hệ thống Lệnh](commands.html) & [Quyền hạn](permissions.html) — Lệnh Player, Party và Admin.
4. [Cấu trúc Arena YAML](arena-files.html) & [Stage Actions (23 loại)](stage-actions.html) — Thiết kế màn chơi.
5. [Phần thưởng & Affixes](rewards-affixes.html) — Tier pool, Roulette và Mythic+ affixes.
6. [World & Schematic Studio](world-schematic.html) & [In-Game Editor](editor.html) — Dựng map và chuyển đổi từ SinceDungeon.
7. [Developer API](developer-api.html) — Mở rộng mọi hệ thống bằng Java API.
