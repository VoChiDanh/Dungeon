---
title: Trình sửa In-Game Editor
description: Chỉnh sửa 100% thiết lập arena, waves, stages và actions ngay trong Minecraft.
en_url: /editor.html
---

Mở trình chỉnh sửa bằng lệnh `/dungeonadmin editor` (cần quyền `dungeon.admin`).

## Các màn hình Editor

1. **Danh sách Arena (`ArenaListEditorGUI`)**: Xem, tạo mới hoặc nhấn để chỉnh sửa arena.
2. **Cài đặt Arena (`ArenaSettingsEditorGUI`)**:
   - Bật/tắt `enabled` và chế độ công khai `public`.
   - Đặt vị trí **Lobby**, **Start**, **Exit** tại tọa độ đang đứng (tự tính offset tương đối nếu là `SCHEMATIC_BASED`).
   - Mở **Waves Editor**, **Gates Editor**, **Requirements Editor**, **Rewards Editor**.
   - Mở **Stages & Actions Editor** (`StageListEditorGUI` → `StageDetailEditorGUI` → `ActionTypePickerGUI`).
   - Mở **Advanced YAML Editor** (`AdvancedYamlEditorGUI`) để sửa **100% mọi key YAML** trong `arenas/<id>.yml`.
   - Dịch chuyển tới **Studio** hoặc **Lưu Studio Schematic**.

## Điều khiển Advanced YAML Editor

- **Chuột trái**: Nhập giá trị mới qua chat (tin nhắn được hủy đồng bộ ngay lập tức, không hiện ra chat công khai).
- **Chuột phải vào Boolean**: Đảo trạng thái `true` / `false` tức thì.
- **Chuột phải vào Location/Target/Center/Trigger/Corner**: Lấy tọa độ đang đứng (tính theo tâm Studio nếu ở chế độ `SCHEMATIC_BASED`).
- **Shift + Chuột phải**: Xóa đường dẫn YAML.
- **+ Thêm đường dẫn YAML**: Nhập `path=value` trong chat (VD: `settings.cooldown-seconds=300`).
