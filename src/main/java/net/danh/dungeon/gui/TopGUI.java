package net.danh.dungeon.gui;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.database.TopRecord;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class TopGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;
    private final DateTimeFormatter dateFormatter;

    public TopGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("top_leaderboard", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, arena.getDisplayName(), Map.of("arena", arena.getDisplayName()));
        this.inventory = Bukkit.createInventory(this, size, title);

        String pattern = config.getString("date-format", plugin.getConfigManager().getLeaderboardDateFormat());
        DateTimeFormatter fmt;
        try {
            fmt = DateTimeFormatter.ofPattern(pattern);
        } catch (IllegalArgumentException e) {
            fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        }
        this.dateFormatter = fmt;
    }

    public void open() {
        int maxEntries = config.getInt("max-entries", plugin.getConfigManager().getLeaderboardMaxEntries());
        plugin.getTopManager().getTopRecords(arena.getId(), maxEntries).thenAccept(records -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                populate(records);
                player.openInventory(inventory);
            });
        });
    }

    private void populate(@NotNull List<TopRecord> records) {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));

        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 49);
        inventory.setItem(closeSlot, plugin.getGuiManager().getItem(config, "close-button"));

        List<Integer> recordSlots = config.getIntegerList("record-slots");
        if (recordSlots.isEmpty()) {
            recordSlots = List.of(10, 11, 12, 13, 14, 15, 16, 19, 20, 21);
        }

        ConfigurationSection recordItemSec = config.getConfigurationSection("record-item");
        if (recordItemSec == null) {
            return;
        }

        for (int i = 0; i < records.size() && i < recordSlots.size(); i++) {
            TopRecord record = records.get(i);
            int slot = recordSlots.get(i);

            int minutes = record.clearTimeSeconds() / 60;
            int seconds = record.clearTimeSeconds() % 60;
            String timeFormatted = String.format("%02d:%02d", minutes, seconds);

            String dateStr = Instant.ofEpochMilli(record.completedAtMillis())
                    .atZone(ZoneId.systemDefault())
                    .format(dateFormatter);

            Map<String, String> placeholders = Map.of(
                    "rank_num", String.valueOf(i + 1),
                    "players", record.playerNames(),
                    "clear_time", timeFormatted,
                    "speedrun_rank", record.rank(),
                    "date", dateStr,
                    "party_size", String.valueOf(record.partySize())
            );

            ItemStack item = ItemBuilder.fromConfig(recordItemSec, placeholders).build();
            inventory.setItem(slot, item);
        }
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 49);

        if (slot == closeSlot) {
            player.closeInventory();
        } else if (slot == backSlot) {
            new PlayerDungeonListGUI(plugin, player).open();
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
