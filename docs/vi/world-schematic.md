---
title: World & Schematic Studio
description: Cấu hình clone world WORLD_BASED, Studio .nbt không cần plugin phụ, WorldEdit .schem và import từ SinceDungeon.
en_url: /world-schematic.html
---

## `WORLD_BASED` (Clone Template World)

Đặt `instance-mode: "WORLD_BASED"` và `world-template: "TenWorldMau"` trong `arenas/<id>.yml`.
- Khi bắt đầu trận, `WorldInstanceEngine` clone bất đồng bộ `TenWorldMau` thành `dungeon_inst_<session>` và tự gắn vào **Multiverse-Inventories** (nếu có).
- Khi trận kết thúc, world tạm được unload, gỡ khỏi Multiverse-Inventories và xóa khỏi ổ đĩa.
- Khi server khởi động, mọi thư mục `dungeon_inst_*` còn sót lại sau sự cố crash sẽ tự động được dọn sạch.

## `SCHEMATIC_BASED` (Studio `.nbt` không cần plugin phụ)

1. Tạo arena: `/dungeonadmin create catacomb SCHEMATIC_BASED`
2. Vào phòng dựng: `/dungeonadmin studio catacomb`
3. Xây dựng dungeon xung quanh khối vàng tâm Origin `(500000, 64, 500000)`.
4. Lưu schematic: `/dungeonadmin savestudio catacomb` → xuất ra `plugins/Dungeon/schematics/catacomb.nbt`.

## Dùng file `.schem` của WorldEdit / FAWE

1. Chép file vào `plugins/Dungeon/schematics/my_map.schem`.
2. Đặt `schematic-file: "my_map.schem"` trong `arenas/my_map.yml`.
3. `WorldEditStructureAdapter` sẽ tự dùng WorldEdit/FAWE cho `.schem` và giữ `PaperStructureAdapter` cho `.nbt`.

## Chuyển đổi từ SinceDungeon

1. Chép các file YAML cũ vào `plugins/SinceDungeon/dungeons/`.
2. Chạy `/dungeonadmin import sincedungeon`.
3. Toàn bộ map sẽ được chuyển đổi sang `plugins/Dungeon/arenas/` và tải lại tự động.
