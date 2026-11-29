package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonWave;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class WaveListEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;

    public WaveListEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("editor_wave_list", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Waves - <arena_id></bold></gold>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        List<DungeonWave> waves = arena.getWaves();
        for (int i = 0; i < waves.size() && i < 45; i++) {
            DungeonWave wave = waves.get(i);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("arena_id", arena.getId());
            placeholders.put("wave_number", String.valueOf(wave.getWaveNumber()));
            placeholders.put("condition", wave.getConditionType());
            placeholders.put("delay", String.valueOf(wave.getDelaySeconds()));
            placeholders.put("mob_count", String.valueOf(wave.getMobs().size()));
            placeholders.put("spawner_count", String.valueOf(wave.getSpawners().size()));

            String nameFormat = config != null ? config.getString("wave-format.name", "<aqua><bold>Wave #<wave_number></bold></aqua>") : "<aqua><bold>Wave #<wave_number></bold></aqua>";
            Component nameComp = TextUtil.parse(nameFormat, placeholders);

            List<Component> lore = new ArrayList<>();
            if (config != null) {
                for (String line : config.getStringList("wave-format.lore")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            ItemStack icon = new ItemBuilder(Material.SPAWNER)
                    .name(nameComp)
                    .loreComponents(lore)
                    .build();

            inventory.setItem(i, icon);
        }

        int addSlot = plugin.getGuiManager().getSlot(config, "add-wave", 49);
        int nextWave = waves.size() + 1;
        inventory.setItem(addSlot, plugin.getGuiManager().getItem(config, "add-wave", Map.of("next_wave", String.valueOf(nextWave))));

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        int addSlot = plugin.getGuiManager().getSlot(config, "add-wave", 49);

        if (slot == backSlot) {
            new ArenaSettingsEditorGUI(plugin, player, arena).open();
            return;
        }

        if (slot == addSlot) {
            int nextNum = arena.getWaves().size() + 1;
            DungeonWave newWave = new DungeonWave(nextNum, "Wave " + nextNum, 5, "KILL_ALL", 60, new ArrayList<>(), new ArrayList<>());
            arena.getWaves().add(newWave);
            plugin.getArenaManager().saveArena(arena);
            populate();
            return;
        }

        if (slot >= 0 && slot < arena.getWaves().size()) {
            DungeonWave wave = arena.getWaves().get(slot);
            if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
                arena.getWaves().remove(slot);
                // Re-number remaining waves
                for (int i = 0; i < arena.getWaves().size(); i++) {
                    DungeonWave w = arena.getWaves().get(i);
                    arena.getWaves().set(i, new DungeonWave(i + 1, w.getDisplayName(), w.getDelaySeconds(), w.getConditionType(), w.getSurviveTimeSeconds(), w.getSpawners(), w.getMobs()));
                }
                plugin.getArenaManager().saveArena(arena);
                populate();
            } else {
                new WaveDetailEditorGUI(plugin, player, arena, wave).open();
            }
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
