package net.danh.dungeon.gui.editor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AdvancedYamlEditorGUI implements CustomGUI {

    private static final int ITEMS_PER_PAGE = 45;

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final String rootPath;
    private final int page;
    private final Inventory inventory;
    private final Runnable onBack;
    private final List<String> leafPaths = new ArrayList<>();

    public AdvancedYamlEditorGUI(
            @NotNull Dungeon plugin,
            @NotNull Player player,
            @NotNull DungeonArena arena,
            @NotNull String rootPath,
            int page,
            @Nullable Runnable onBack
    ) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.rootPath = rootPath;
        this.page = Math.max(0, page);
        this.onBack = onBack;
        String title = plugin.getLanguageManager().getRawString("editor.yaml-title", player,
                "<dark_purple><bold>YAML: <path></bold></dark_purple>");
        this.inventory = Bukkit.createInventory(this, 54,
                TextUtil.parse(title, Map.of("path", rootPath.isEmpty() ? arena.getId() : rootPath)));
        populate();
    }

    private File getArenaFile() {
        return new File(plugin.getDataFolder(), "arenas/" + arena.getId() + ".yml");
    }

    private void populate() {
        inventory.clear();
        leafPaths.clear();

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
        ConfigurationSection target = rootPath.isEmpty() ? cfg : cfg.getConfigurationSection(rootPath);
        if (target != null) {
            collectLeaves(target, rootPath, leafPaths);
        }

        int start = page * ITEMS_PER_PAGE;
        for (int i = start; i < leafPaths.size() && i < start + ITEMS_PER_PAGE; i++) {
            String path = leafPaths.get(i);
            Object val = cfg.get(path);
            Material mat = (val instanceof Boolean) ? ((Boolean) val ? Material.LIME_DYE : Material.GRAY_DYE)
                    : (val instanceof List) ? Material.WRITABLE_BOOK : Material.PAPER;

            String vFmt = plugin.getLanguageManager().getRawString("editor.yaml-lore-value", player, "<gray>Value: <white><value></white>");
            String eFmt = plugin.getLanguageManager().getRawString("editor.yaml-lore-edit", player, "<green>Left-Click: Edit | Right-Click: Toggle/Here</green>");
            String dFmt = plugin.getLanguageManager().getRawString("editor.yaml-lore-delete", player, "<red>Shift+Right-Click: Delete</red>");

            ItemStack item = new ItemBuilder(mat)
                    .name(TextUtil.parse("<yellow>" + path + "</yellow>"))
                    .lore(List.of(
                            TextUtil.replace(vFmt, Map.of("value", String.valueOf(val))),
                            eFmt,
                            dFmt
                    ))
                    .build();
            inventory.setItem(i - start, item);
        }

        if (page > 0) {
            inventory.setItem(45, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.prev-page", player, "<yellow>Prev</yellow>")))
                    .build());
        }
        inventory.setItem(46, new ItemBuilder(Material.BARRIER)
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.back", player, "<red>Back</red>")))
                .build());
        inventory.setItem(49, new ItemBuilder(Material.EMERALD)
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("editor.yaml-add-path", player, "<green>+ Add YAML Path</green>")))
                .build());
        if ((page + 1) * ITEMS_PER_PAGE < leafPaths.size()) {
            inventory.setItem(53, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.next-page", player, "<yellow>Next</yellow>")))
                    .build());
        }
    }

    private void collectLeaves(@NotNull ConfigurationSection sec, @NotNull String prefix, @NotNull List<String> out) {
        for (String key : sec.getKeys(false)) {
            String full = prefix.isEmpty() ? key : prefix + "." + key;
            if (sec.isConfigurationSection(key)) {
                ConfigurationSection sub = sec.getConfigurationSection(key);
                if (sub != null) {
                    collectLeaves(sub, full, out);
                }
            } else {
                out.add(full);
            }
        }
    }

    private void saveAndReload(@NotNull YamlConfiguration cfg) {
        try {
            cfg.save(getArenaFile());
            plugin.getArenaManager().reload();
        } catch (IOException ignored) {
        }
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= 54) {
            return;
        }
        if (slot == 45 && page > 0) {
            new AdvancedYamlEditorGUI(plugin, player, arena, rootPath, page - 1, onBack).open();
            return;
        }
        if (slot == 46) {
            if (onBack != null) {
                onBack.run();
            } else {
                new ArenaSettingsEditorGUI(plugin, player, arena).open();
            }
            return;
        }
        if (slot == 53 && (page + 1) * ITEMS_PER_PAGE < leafPaths.size()) {
            new AdvancedYamlEditorGUI(plugin, player, arena, rootPath, page + 1, onBack).open();
            return;
        }
        if (slot == 49) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.yaml-add-path", input -> {
                String[] parts = input.split("=", 2);
                if (parts.length == 2) {
                    String rel = parts[0].trim();
                    String full = rootPath.isEmpty() ? rel : rootPath + "." + rel;
                    YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
                    cfg.set(full, parseTypedValue(parts[1].trim()));
                    saveAndReload(cfg);
                }
                Bukkit.getScheduler().runTask(plugin, () ->
                        new AdvancedYamlEditorGUI(plugin, player, arena, rootPath, page, onBack).open());
            });
            return;
        }

        int idx = page * ITEMS_PER_PAGE + slot;
        if (idx >= leafPaths.size()) {
            return;
        }
        String path = leafPaths.get(idx);
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
        Object current = cfg.get(path);
        ClickType click = event.getClick();

        if (click == ClickType.SHIFT_RIGHT) {
            cfg.set(path, null);
            saveAndReload(cfg);
            populate();
            return;
        }

        if (click.isRightClick()) {
            if (current instanceof Boolean b) {
                cfg.set(path, !b);
                saveAndReload(cfg);
                populate();
                return;
            }
            String lower = path.toLowerCase();
            if (lower.contains("loc") || lower.contains("target") || lower.contains("center")
                    || lower.contains("trigger") || lower.contains("corner")) {
                cfg.set(path, formatHereCoord());
                saveAndReload(cfg);
                populate();
                return;
            }
        }

        plugin.getEditorManager().requestChatInput(player, "editor.prompts.yaml-edit-value", input -> {
            if ("here".equalsIgnoreCase(input.trim())) {
                cfg.set(path, formatHereCoord());
            } else if (current instanceof List) {
                List<String> list = new ArrayList<>();
                for (String s : input.split(",")) {
                    if (!s.trim().isEmpty()) {
                        list.add(s.trim());
                    }
                }
                cfg.set(path, list);
            } else {
                cfg.set(path, parseTypedValue(input.trim()));
            }
            saveAndReload(cfg);
            Bukkit.getScheduler().runTask(plugin, () ->
                    new AdvancedYamlEditorGUI(plugin, player, arena, rootPath, page, onBack).open());
        });
    }

    @NotNull
    private String formatHereCoord() {
        Location loc = player.getLocation();
        if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
            double dx = Math.round((loc.getX() - 500000.0) * 10.0) / 10.0;
            double dy = Math.round((loc.getY() - 64.0) * 10.0) / 10.0;
            double dz = Math.round((loc.getZ() - 500000.0) * 10.0) / 10.0;
            return dx + "," + dy + "," + dz;
        }
        return loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    @NotNull
    private Object parseTypedValue(@NotNull String raw) {
        if ("true".equalsIgnoreCase(raw)) return true;
        if ("false".equalsIgnoreCase(raw)) return false;
        if (raw.startsWith("[") && raw.endsWith("]")) {
            String inner = raw.substring(1, raw.length() - 1).trim();
            if (inner.isEmpty()) return List.of();
            return Arrays.stream(inner.split(",")).map(String::trim).toList();
        }
        try {
            if (raw.contains(".")) return Double.parseDouble(raw);
            return Integer.parseInt(raw);
        } catch (NumberFormatException ignored) {
            return raw;
        }
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
