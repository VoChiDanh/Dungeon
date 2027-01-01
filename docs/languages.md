---
title: Languages & GUIs
description: Multi-language bundles (en, vi, zh), per-player locale detection, and customizable GUI YAML files.
vi_url: /vi/languages.html
---

## Built-in Locales

- **English (`en`)**: `languages/en/messages.yml` + `languages/en/guis/*.yml`
- **Vietnamese (`vi`)**: `languages/vi/messages.yml` + `languages/vi/guis/*.yml`
- **Chinese (`zh`)**: `languages/zh/messages.yml` (GUI layouts automatically fall back to `en/guis/` if not overridden)

When `language.per-player-language: true`, each player automatically receives messages and GUIs matching their Minecraft client locale. Players can also override this with `/dungeon lang <code|auto>`.

## Formatting Rules

- All messages use **MiniMessage** (`<gradient:...>`, `<gold>`, `<yellow>`, etc.).
- GUI item names and lore automatically disable Minecraft's default italic styling (`decorationIfAbsent(ITALIC, FALSE)`), while preserving explicit `<italic>` tags.
