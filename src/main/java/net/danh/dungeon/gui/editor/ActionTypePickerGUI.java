package net.danh.dungeon.gui.editor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public final class ActionTypePickerGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final int stageNumber;
    private final Inventory inventory;
    private final List<String> types;

    public ActionTypePickerGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, int stageNumber) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.stageNumber = stageNumber;
        this.types = new ArrayList<>(plugin.getStageActionRegistry().getRegisteredTypes());
        Collections.sort(this.types);
        String title = plugin.getLanguageManager().getRawString("editor.action-picker-title", player,
                "<dark_purple><bold>Select Action Type</bold></dark_purple>");
        this.inventory = Bukkit.createInventory(this, 54, TextUtil.parse(title));
        populate();
    }

    private void populate() {
        String loreFmt = plugin.getLanguageManager().getRawString("editor.action-picker-lore", player,
                "<green>Click to add this action to Stage #<stage></green>");
        for (int i = 0; i < types.size() && i < 45; i++) {
            String type = types.get(i);
            inventory.setItem(i, new ItemBuilder(Material.PAPER)
                    .name(TextUtil.parse("<aqua>" + type + "</aqua>"))
                    .lore(List.of(TextUtil.replace(loreFmt, Map.of("stage", String.valueOf(stageNumber)))))
                    .build());
        }
        inventory.setItem(45, new ItemBuilder(Material.BARRIER)
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.back", player, "<red>Back</red>")))
                .build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot == 45) {
            new StageDetailEditorGUI(plugin, player, arena, stageNumber).open();
            return;
        }
        if (slot < 0 || slot >= types.size()) {
            return;
        }
        String type = types.get(slot);
        File file = new File(plugin.getDataFolder(), "arenas/" + arena.getId() + ".yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        String basePath = "stages." + stageNumber + ".actions";
        int idx = 1;
        while (cfg.contains(basePath + ".action_" + idx)) {
            idx++;
        }
        String actionId = "action_" + idx;
        String actionPath = basePath + "." + actionId;
        cfg.set(actionPath + ".type", type);
        populateDefaults(cfg, actionPath, type);
        try {
            cfg.save(file);
            plugin.getArenaManager().reload();
        } catch (IOException ignored) {
        }
        new AdvancedYamlEditorGUI(plugin, player, arena, actionPath, 0,
                () -> new StageDetailEditorGUI(plugin, player, arena, stageNumber).open()).open();
    }

    private void populateDefaults(@NotNull YamlConfiguration cfg, @NotNull String path, @NotNull String type) {
        switch (type) {
            case "REACH_LOCATION" -> {
                cfg.set(path + ".target", "0,64,0");
                cfg.set(path + ".radius", 3.0);
            }
            case "TELEPORT" -> cfg.set(path + ".location", "0,64,0");
            case "SPAWN_WAVE" -> {
                cfg.set(path + ".mob", "ZOMBIE");
                cfg.set(path + ".amount", 5);
                cfg.set(path + ".locations", List.of("0,64,0"));
            }
            case "MYTHIC_WAVE" -> {
                cfg.set(path + ".mob", "SkeletonKing");
                cfg.set(path + ".amount", 1);
                cfg.set(path + ".level", 1);
                cfg.set(path + ".locations", List.of("0,64,0"));
            }
            case "BOSS_BATTLE" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".mob", "WITHER_SKELETON");
                cfg.set(path + ".custom_name", "<red><bold>Dungeon Boss</bold></red>");
                cfg.set(path + ".base_health", 500.0);
            }
            case "UNLOCK_DOOR" -> {
                cfg.set(path + ".key_id", "gate_key");
                cfg.set(path + ".trigger", "0,64,0");
                cfg.set(path + ".corner1", "-1,64,0");
                cfg.set(path + ".corner2", "1,67,0");
            }
            case "LOOT_CHEST" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".per_player", false);
                cfg.set(path + ".items.13", "DIAMOND:3");
            }
            default -> cfg.set(path + ".start_message", "<yellow>Objective started!</yellow>");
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
