---
title: Ngôn ngữ & Giao diện
description: Đa ngôn ngữ (en, vi, zh), tự động theo client và tùy biến YAML GUI.
en_url: /languages.html
---

## Các gói ngôn ngữ tích hợp

- **Tiếng Anh (`en`)**: `languages/en/messages.yml` + `languages/en/guis/*.yml`
- **Tiếng Việt (`vi`)**: `languages/vi/messages.yml` + `languages/vi/guis/*.yml`
- **Tiếng Trung (`zh`)**: `languages/zh/messages.yml` (giao diện GUI tự fallback về `en/guis/` nếu chưa tùy biến riêng)

Khi `language.per-player-language: true`, plugin tự nhận diện ngôn ngữ client Minecraft của từng người chơi. Người chơi có thể tự đổi bằng `/dungeon lang <code|auto>`.

## Quy chuẩn hiển thị

- Toàn bộ văn bản hỗ trợ **MiniMessage** (`<gradient:...>`, `<gold>`, `<yellow>`, v.v.).
- Tên và lore item trong GUI tự động tắt in nghiêng mặc định của Minecraft (`decorationIfAbsent(ITALIC, FALSE)`), nhưng vẫn giữ nguyên nếu bạn chủ động dùng thẻ `<italic>`.
