package net.danh.dungeon.gui.editor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class StageDetailEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final int stageNumber;
    private final Inventory inventory;
    private final List<String> actionIds = new ArrayList<>();

    public StageDetailEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, int stageNumber) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.stageNumber = stageNumber;
        String title = plugin.getLanguageManager().getRawString("editor.stage-detail-title", player,
                "<dark_purple><bold>Stage #<stage> Actions</bold></dark_purple>");
        this.inventory = Bukkit.createInventory(this, 54,
                TextUtil.parse(title, Map.of("stage", String.valueOf(stageNumber))));
        populate();
    }

    private File getArenaFile() {
        return new File(plugin.getDataFolder(), "arenas/" + arena.getId() + ".yml");
    }

    private void populate() {
        inventory.clear();
        actionIds.clear();
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
        ConfigurationSection actionsSec = cfg.getConfigurationSection("stages." + stageNumber + ".actions");
        if (actionsSec != null) {
            actionIds.addAll(actionsSec.getKeys(false));
        }

        for (int i = 0; i < actionIds.size() && i < 45; i++) {
            String actionId = actionIds.get(i);
            String type = cfg.getString("stages." + stageNumber + ".actions." + actionId + ".type", "UNKNOWN");
            String typeFmt = plugin.getLanguageManager().getRawString("editor.action-lore-type", player, "<gray>Type: <aqua><type></aqua>");
            String editFmt = plugin.getLanguageManager().getRawString("editor.action-lore-edit", player, "<green>Left-Click: Edit Parameters</green>");
            String delFmt = plugin.getLanguageManager().getRawString("editor.yaml-lore-delete", player, "<red>Shift+Right-Click: Delete</red>");

            ItemStack item = new ItemBuilder(Material.COMMAND_BLOCK)
                    .name(TextUtil.parse("<yellow>" + actionId + "</yellow>"))
                    .lore(List.of(
                            TextUtil.replace(typeFmt, Map.of("type", type)),
                            editFmt,
                            delFmt
                    ))
                    .build();
            inventory.setItem(i, item);
        }

        inventory.setItem(45, new ItemBuilder(Material.BARRIER)
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.back", player, "<red>Back</red>")))
                .build());
        inventory.setItem(49, new ItemBuilder(Material.EMERALD)
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("editor.action-add", player, "<green>+ Add Action</green>")))
                .build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot == 45) {
            new StageListEditorGUI(plugin, player, arena).open();
            return;
        }
        if (slot == 49) {
            new ActionTypePickerGUI(plugin, player, arena, stageNumber).open();
            return;
        }
        if (slot >= 0 && slot < actionIds.size()) {
            String actionId = actionIds.get(slot);
            if (event.getClick() == ClickType.SHIFT_RIGHT) {
                YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
                cfg.set("stages." + stageNumber + ".actions." + actionId, null);
                try {
                    cfg.save(getArenaFile());
                    plugin.getArenaManager().reload();
                } catch (IOException ignored) {
                }
                populate();
            } else {
                String path = "stages." + stageNumber + ".actions." + actionId;
                new AdvancedYamlEditorGUI(plugin, player, arena, path, 0,
                        () -> new StageDetailEditorGUI(plugin, player, arena, stageNumber).open()).open();
            }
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
