package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonWave;
import net.danh.dungeon.model.MobSpawnerPoint;
import net.danh.dungeon.model.RelativeVector;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class WaveDetailEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final DungeonWave wave;
    private final Inventory inventory;
    private final FileConfiguration config;

    public WaveDetailEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, @NotNull DungeonWave wave) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.wave = wave;
        this.config = plugin.getGuiManager().getGUIConfig("editor_wave_detail", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Map<String, String> titlePlaceholders = Map.of(
                "arena_id", arena.getId(),
                "wave_number", String.valueOf(wave.getWaveNumber())
        );
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Wave #<wave_number> - <arena_id></bold></gold>", titlePlaceholders);
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("arena_id", arena.getId());
        placeholders.put("wave_number", String.valueOf(wave.getWaveNumber()));
        placeholders.put("condition", wave.getConditionType());
        placeholders.put("duration", String.valueOf(wave.getSurviveTimeSeconds()));
        placeholders.put("delay", String.valueOf(wave.getDelaySeconds()));
        placeholders.put("mob_count", String.valueOf(wave.getMobs().size()));
        placeholders.put("spawner_count", String.valueOf(wave.getSpawners().size()));

        setItem("condition", 11, placeholders);
        setItem("survive-time", 12, placeholders);
        setItem("countdown-delay", 13, placeholders);
        setItem("mobs-editor", 15, placeholders);
        setItem("add-spawner", 24, placeholders);
        setItem("delete-wave", 49, placeholders);
        setItem("back-button", 45, placeholders);
    }

    private void setItem(String key, int defaultSlot, Map<String, String> placeholders) {
        int slot = plugin.getGuiManager().getSlot(config, key, defaultSlot);
        ItemStack item = plugin.getGuiManager().getItem(config, key, placeholders);
        inventory.setItem(slot, item);
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        ClickType click = event.getClick();

        int conditionSlot = plugin.getGuiManager().getSlot(config, "condition", 11);
        int surviveSlot = plugin.getGuiManager().getSlot(config, "survive-time", 12);
        int delaySlot = plugin.getGuiManager().getSlot(config, "countdown-delay", 13);
        int mobsSlot = plugin.getGuiManager().getSlot(config, "mobs-editor", 15);
        int spawnerSlot = plugin.getGuiManager().getSlot(config, "add-spawner", 24);
        int deleteSlot = plugin.getGuiManager().getSlot(config, "delete-wave", 49);
        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);

        if (slot == backSlot) {
            new WaveListEditorGUI(plugin, player, arena).open();
            return;
        }

        if (slot == conditionSlot) {
            if (wave.getConditionType().equalsIgnoreCase("KILL_ALL")) {
                wave.setConditionType("SURVIVE_TIME");
            } else {
                wave.setConditionType("KILL_ALL");
            }
            plugin.getArenaManager().saveArena(arena);
            populate();
            return;
        }

        if (slot == surviveSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.wave-survive-time", input -> {
                try {
                    int seconds = Integer.parseInt(input.trim());
                    wave.setSurviveTimeSeconds(Math.max(5, seconds));
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new WaveDetailEditorGUI(plugin, player, arena, wave).open());
            });
            return;
        }

        if (slot == delaySlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.wave-delay", input -> {
                try {
                    int seconds = Integer.parseInt(input.trim());
                    wave.setDelaySeconds(Math.max(0, seconds));
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new WaveDetailEditorGUI(plugin, player, arena, wave).open());
            });
            return;
        }

        if (slot == spawnerSlot) {
            Location loc = player.getLocation();
            if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
                Location origin = new Location(loc.getWorld(), 500000.0, 64.0, 500000.0);
                wave.getSpawners().add(MobSpawnerPoint.relative(RelativeVector.fromLocations(loc, origin)));
            } else {
                wave.getSpawners().add(MobSpawnerPoint.absolute(loc));
            }
            plugin.getArenaManager().saveArena(arena);
            plugin.getLanguageManager().sendMessage(player, "editor.spawner-added");
            populate();
            return;
        }

        if (slot == mobsSlot) {
            new MobEditorGUI(plugin, player, arena, wave).open();
            return;
        }

        if (slot == deleteSlot) {
            arena.getWaves().remove(wave);
            for (int i = 0; i < arena.getWaves().size(); i++) {
                DungeonWave w = arena.getWaves().get(i);
                arena.getWaves().set(i, new DungeonWave(i + 1, w.getDisplayName(), w.getDelaySeconds(), w.getConditionType(), w.getSurviveTimeSeconds(), w.getSpawners(), w.getMobs()));
            }
            plugin.getArenaManager().saveArena(arena);
            new WaveListEditorGUI(plugin, player, arena).open();
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
