---
title: Bắt đầu nhanh
description: Yêu cầu hệ thống, cài đặt và tạo dungeon arena đầu tiên.
en_url: /getting-started.html
---

## Yêu cầu hệ thống

| Thành phần | Phiên bản | Bắt buộc |
|---|---|---|
| **Java** | 21 trở lên (biên dịch với Java 25) | Có |
| **Paper** | `1.21+` / `26.3+` | Có |
| **Vault** | 1.7.1+ | Tùy chọn (Thưởng tiền & phí vào cửa) |
| **MythicMobs** | 5.14+ | Tùy chọn (`MYTHICMOBS`, `MYTHIC_ITEM`, `MYTHIC:<id>`) |
| **PlaceholderAPI** | 2.11.7+ | Tùy chọn (`%dungeon_*%`, `%dungeontop_*%`, điều kiện `PLACEHOLDER`) |
| **MMOItems / MythicLib** | 6.10+ / 1.7+ | Tùy chọn (Thưởng `MMOITEM`) |
| **WorldEdit / FAWE** | 7.3+ | Tùy chọn (Chỉ cần cho `.schem`; `.nbt` không cần plugin phụ) |
| **Multiverse-Inventories** | v4 hoặc v5 | Tùy chọn (Tự động liên kết world clone trong `WORLD_BASED`) |

## Cài đặt

1. Tải file `Dungeon-27.1.0.jar` từ GitHub Releases.
2. Chép vào thư mục `plugins/` của server Paper.
3. Khởi động server để plugin tự tạo `plugins/Dungeon/config.yml`, `languages/`, và các arena mẫu (`zombie_crypt.yml`, `catacomb_schematic.yml`).
4. Dùng `/dungeon` trong game để duyệt danh sách dungeon hoặc `/dungeonadmin editor` để chỉnh sửa.

> **Chuyển từ SinceDungeon sang?** Chép các file `dungeons/*.yml` cũ vào `plugins/SinceDungeon/dungeons/` rồi chạy `/dungeonadmin import sincedungeon` để tự động chuyển đổi sang `plugins/Dungeon/arenas/`.
