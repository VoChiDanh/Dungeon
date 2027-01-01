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

public final class StageListEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final List<Integer> stageNumbers = new ArrayList<>();

    public StageListEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        String title = plugin.getLanguageManager().getRawString("editor.stages-title", player,
                "<dark_purple><bold>Stages: <arena></bold></dark_purple>");
        this.inventory = Bukkit.createInventory(this, 54,
                TextUtil.parse(title, Map.of("arena", arena.getId())));
        populate();
    }

    private File getArenaFile() {
        return new File(plugin.getDataFolder(), "arenas/" + arena.getId() + ".yml");
    }

    private void populate() {
        inventory.clear();
        stageNumbers.clear();
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
        ConfigurationSection stagesSec = cfg.getConfigurationSection("stages");
        if (stagesSec != null) {
            for (String key : stagesSec.getKeys(false)) {
                try {
                    stageNumbers.add(Integer.parseInt(key));
                } catch (NumberFormatException ignored) {
                }
            }
            stageNumbers.sort(Integer::compareTo);
        }

        for (int i = 0; i < stageNumbers.size() && i < 45; i++) {
            int stageNum = stageNumbers.get(i);
            ConfigurationSection actionsSec = cfg.getConfigurationSection("stages." + stageNum + ".actions");
            int actionCount = actionsSec != null ? actionsSec.getKeys(false).size() : 0;
            String nameFmt = plugin.getLanguageManager().getRawString("editor.stage-name", player, "<gold>Stage #<stage></gold>");
            String actFmt = plugin.getLanguageManager().getRawString("editor.stage-lore-actions", player, "<gray>Actions: <yellow><count></yellow>");
            String editFmt = plugin.getLanguageManager().getRawString("editor.stage-lore-edit", player, "<green>Left-Click: Edit Actions</green>");
            String delFmt = plugin.getLanguageManager().getRawString("editor.yaml-lore-delete", player, "<red>Shift+Right-Click: Delete</red>");

            ItemStack item = new ItemBuilder(Material.BOOK)
                    .name(TextUtil.parse(nameFmt, Map.of("stage", String.valueOf(stageNum))))
                    .lore(List.of(
                            TextUtil.replace(actFmt, Map.of("count", String.valueOf(actionCount))),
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
                .name(TextUtil.parse(plugin.getLanguageManager().getRawString("editor.stage-add", player, "<green>+ Add Stage</green>")))
                .build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot == 45) {
            new ArenaSettingsEditorGUI(plugin, player, arena).open();
            return;
        }
        if (slot == 49) {
            int nextStage = stageNumbers.isEmpty() ? 1 : stageNumbers.get(stageNumbers.size() - 1) + 1;
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
            cfg.set("stages." + nextStage + ".chance", 100.0);
            cfg.createSection("stages." + nextStage + ".actions");
            try {
                cfg.save(getArenaFile());
                plugin.getArenaManager().reload();
            } catch (IOException ignored) {
            }
            populate();
            return;
        }
        if (slot >= 0 && slot < stageNumbers.size()) {
            int stageNum = stageNumbers.get(slot);
            if (event.getClick() == ClickType.SHIFT_RIGHT) {
                YamlConfiguration cfg = YamlConfiguration.loadConfiguration(getArenaFile());
                cfg.set("stages." + stageNum, null);
                try {
                    cfg.save(getArenaFile());
                    plugin.getArenaManager().reload();
                } catch (IOException ignored) {
                }
                populate();
            } else {
                new StageDetailEditorGUI(plugin, player, arena, stageNum).open();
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
