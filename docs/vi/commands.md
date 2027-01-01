---
title: Hệ thống Lệnh
description: Toàn bộ lệnh Player, Party và Admin trong Dungeon.
en_url: /commands.html
---

Tên lệnh gốc và aliases có thể tùy biến trong `config.yml` tại mục `commands:`.

## Lệnh Người chơi (`/dungeon`, `/dg`, `/inst`)

| Lệnh | Mô tả |
|---|---|
| `/dungeon` / `list` / `gui` | Mở GUI danh sách Dungeon. |
| `/dungeon join <id>` | Tham gia dungeon công khai (admin có thể vào cả map private). |
| `/dungeon join <id> <target>` | *(Admin/Console)* Đưa người chơi khác vào dungeon. |
| `/dungeon leave` | Rời khỏi phiên dungeon hiện tại. |
| `/dungeon lives` | Xem số mạng sống, tối đa và thời gian hồi kế tiếp. |
| `/dungeon revive <player>` | Hồi sinh đồng đội đang spectate bằng Tinh Thể Linh Hồn. |
| `/dungeon top <id>` | Mở GUI Bảng xếp hạng 4 tab của arena. |
| `/dungeon lang <en\|vi\|zh\|auto>` | Đổi ngôn ngữ hiển thị cá nhân. |
| `/dungeon party <lệnh>` | Quản lý đội nhóm (giống `/party`). |

## Lệnh Party độc lập (`/party`, `/p`, `/pt`)

Hoạt động khi `commands.standalone-party-enabled: true` (và luôn dùng được qua `/dungeon party ...`).

| Lệnh | Mô tả |
|---|---|
| `/party create` | Tạo nhóm mới. |
| `/party invite <player>` | Mời người chơi đang online vào nhóm. |
| `/party accept` | Chấp nhận lời mời vào nhóm. |
| `/party kick <player>` | Đuổi thành viên (chỉ trưởng nhóm). |
| `/party leave` | Rời khỏi nhóm. |
| `/party promote <player>` | Chuyển quyền trưởng nhóm. |
| `/party disband` | Giải tán nhóm (chỉ trưởng nhóm). |
| `/party info` / `list` | Xem danh sách thành viên nhóm. |
| `/party chat <tin_nhắn>` | Nhắn tin nội bộ trong nhóm. |

## Lệnh Quản trị (`/dungeonadmin`, `/dgadmin`, `/dga`)

Yêu cầu quyền `dungeon.admin`.

| Lệnh | Mô tả |
|---|---|
| `/dungeonadmin` / `editor` | Mở In-Game Arena Editor GUI. |
| `/dungeonadmin create <id> [mode]` | Tạo arena mới (`WORLD_BASED` hoặc `SCHEMATIC_BASED`). |
| `/dungeonadmin delete <id>` | Xóa vĩnh viễn một arena. |
| `/dungeonadmin reload` | Tải lại cấu hình, ngôn ngữ, arena và holograms. |
| `/dungeonadmin studio <id>` | Dịch chuyển tới phòng Studio dựng schematic `.nbt`. |
| `/dungeonadmin savestudio <id>` | Lưu phòng Studio thành `schematics/<id>.nbt`. |
| `/dungeonadmin stage insert <arena> <pos>` | Chèn một stage trống tại `<pos>` và đẩy các stage sau lên. |
| `/dungeonadmin spectate <player>` | Theo dõi người chơi đang ở trong dungeon. |
| `/dungeonadmin getkey <key_id> [amount]` | Nhận chìa khóa Dungeon Key. |
| `/dungeonadmin top reset <arena>` | Xóa toàn bộ bảng xếp hạng của arena. |
| `/dungeonadmin top resetplayer <player> [arena]` | Xóa thống kê xếp hạng của người chơi. |
| `/dungeonadmin lives <player> <add\|reduce\|set\|addmax\|setregenamount\|setregeninterval\|resetregen\|check> [amount] [-s]` | Quản lý mạng sống & hồi phục (`-s` = im lặng). |
| `/dungeonadmin givelifeitem <player> [amount] [-s]` | Trao Tinh Thể Linh Hồn (`-s` = im lặng). |
| `/dungeonadmin resetcooldown <player> [arena]` | Đặt lại cooldown cho một hoặc tất cả arena. |
| `/dungeonadmin cooldown <check\|reset\|resetall\|reduce> <player> [arena\|seconds]` | Kiểm tra, reset hoặc giảm cooldown. |
| `/dungeonadmin givecooldownitem <reset\|reduce> <player> [amount] [seconds]` | Trao vé Reset hoặc Reduce Cooldown. |
| `/dungeonadmin hologram create <arena> <fastest\|partyfastest\|kills\|clears>` | Tạo bảng xếp hạng Hologram (`TextDisplay`). |
| `/dungeonadmin hologram move <id>` | Di chuyển hologram tới vị trí của bạn. |
| `/dungeonadmin hologram delete <id>` | Xóa hologram. |
| `/dungeonadmin import sincedungeon` | Chuyển đổi toàn bộ `SinceDungeon/dungeons/*.yml` sang `Dungeon/arenas/`. |
