---
title: BXH & Holograms
description: Bảng xếp hạng SQLite/MySQL, TopGUI 4 tab, Speedrun Rank và Hologram TextDisplay gốc.
en_url: /leaderboards-holograms.html
---

## 4 Nhóm Bảng xếp hạng

`TopGUI` (`/dungeon top <arena>`) hỗ trợ chuyển 4 tab và phân trang:
1. `FASTEST_TIME` (`fastest`) — Thời gian hoàn thành nhanh nhất (kèm hạng Speedrun `S`/`A`/`B`).
2. `PARTY_FASTEST_TIME` (`partyfastest`) — Thời gian nhanh nhất của nhóm (`party_size > 1`).
3. `MOST_KILLS` (`kills`) — Tổng số quái tiêu diệt nhiều nhất.
4. `MOST_CLEARS` (`clears`) — Số lần hoàn thành dungeon nhiều nhất.

Người chơi có quyền `dungeon.top.ignore` sẽ không bị ghi nhận lên bảng xếp hạng.

## Hologram `TextDisplay` gốc

Không cần cài plugin ngoài như DecentHolograms.
- Tạo: `/dungeonadmin hologram create <arena> <fastest|partyfastest|kills|clears>`
- Di chuyển: `/dungeonadmin hologram move <hologram_id>`
- Xóa: `/dungeonadmin hologram delete <hologram_id>`

Dữ liệu hologram lưu tại `plugins/Dungeon/data/holograms.yml` và tự làm mới bất đồng bộ theo `hologram-leaderboard.update-interval-seconds`.

## Hologram Drops

Khi `hologram-drops.enabled: true`, vật phẩm rơi từ Boss (`custom_drops`) sẽ tự động hiện tên nổi phía trên item.
