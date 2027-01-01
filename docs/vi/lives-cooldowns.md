---
title: Mạng sống & Cooldown
description: Kho mạng sống toàn cục, tự hồi phục, Tinh Thể Linh Hồn, hồi sinh và vé Cooldown.
en_url: /lives-cooldowns.html
---

## Hệ thống Mạng sống (Global Lives)

Mạng sống của người chơi được lưu trong database (`dungeon_player_lives`) và cache khi online.
- Tự động hồi `regen-amount` mạng mỗi `regen-interval-seconds` cho tới `max-lives`.
- Thiết lập theo từng arena:
  - `required-lives-to-join`
  - `lives-deducted-per-death`
  - `lives-deducted-on-leave` / `lives-deducted-on-fail` / `lives-deducted-on-clear`
  - `out-of-lives-action`: `SPECTATE`, `KICK`, hoặc `FAIL`.

## Tinh Thể Linh Hồn & Hồi sinh

- Chuột phải **Tinh Thể Linh Hồn** (`LIFE_ITEM`) để hồi `+1` mạng.
- Dùng `/dungeon revive <player>` trong dungeon để hồi sinh đồng đội đang ở chế độ khán giả (tiêu hao 1 Tinh Thể Linh Hồn).
- Trao vật phẩm: `/dungeonadmin givelifeitem <player> [amount] [-s]`.

## Cooldown & Vé Cooldown

- Cooldown được lưu vào bảng `dungeon_cooldowns` (hỗ trợ SQLite & MySQL).
- `cooldown-on-leave: true` áp dụng cooldown ngay cả khi thoát sớm, mất kết nối hoặc thua.
- **Cooldown Reset Ticket** (`COOLDOWN_RESET`): Chuột phải để xóa toàn bộ cooldown.
- **Cooldown Reduce Ticket** (`COOLDOWN_REDUCE`): Chuột phải để giảm toàn bộ cooldown đi N giây.
