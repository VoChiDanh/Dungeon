---
title: In-Game Editor
description: Manage 100% of arena settings, waves, stages, and actions inside Minecraft.
vi_url: /vi/editor.html
---

Open the editor with `/dungeonadmin editor` (requires `dungeon.admin`).

## Editor Screens

1. **Arena List (`ArenaListEditorGUI`)**: Browse all arenas, create new ones, or click to edit.
2. **Arena Settings (`ArenaSettingsEditorGUI`)**:
   - Toggle `enabled` and `public` visibility.
   - Set **Lobby**, **Start**, and **Exit** locations at your current position (automatically computes relative offsets in `SCHEMATIC_BASED` mode).
   - Open **Waves Editor**, **Gates Editor**, **Requirements Editor**, **Rewards Editor**.
   - Open **Stages & Actions Editor** (`StageListEditorGUI` → `StageDetailEditorGUI` → `ActionTypePickerGUI`).
   - Open **Advanced YAML Editor** (`AdvancedYamlEditorGUI`) to edit **100% of any YAML key** in `arenas/<id>.yml`.
   - Teleport to **Studio** or **Save Studio Schematic**.

## Advanced YAML Editor Controls

- **Left-Click**: Edit value in chat (chat input is cancelled synchronously so it never leaks to public chat).
- **Right-Click on Boolean**: Instant toggle (`true` / `false`).
- **Right-Click on Location/Target/Center/Trigger/Corner**: Sets your current coordinates (relative to Studio origin in `SCHEMATIC_BASED` mode).
- **Shift + Right-Click**: Delete the YAML path.
- **+ Add YAML Path**: Enter `path=value` in chat (e.g., `settings.cooldown-seconds=300`).
