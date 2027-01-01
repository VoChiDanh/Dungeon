package net.danh.dungeon.gui;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.database.TopCategory;
import net.danh.dungeon.database.TopRecord;
import net.danh.dungeon.database.TopStatRecord;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class TopGUI implements CustomGUI {

    private static final int ITEMS_PER_PAGE = 28;

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final TopCategory category;
    private final int page;
    private final Inventory inventory;
    private final FileConfiguration config;
    private final DateTimeFormatter dateFormatter;

    public TopGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this(plugin, player, arena, TopCategory.FASTEST_TIME, 0);
    }

    public TopGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena,
                  @NotNull TopCategory category, int page) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.category = category;
        this.page = Math.max(0, page);
        this.config = plugin.getGuiManager().getGUIConfig("top_leaderboard", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, arena.getDisplayName(), Map.of(
                "arena", arena.getDisplayName(),
                "category", category.name()
        ));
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
        int fetchLimit = plugin.getConfigManager().getRawConfig().getInt("leaderboard.fetch-limit", 50);
        if (category == TopCategory.FASTEST_TIME || category == TopCategory.PARTY_FASTEST_TIME) {
            var future = category == TopCategory.PARTY_FASTEST_TIME
                    ? plugin.getTopManager().getTopPartyRecords(arena.getId(), fetchLimit)
                    : plugin.getTopManager().getTopRecords(arena.getId(), fetchLimit);
            future.thenAccept(records -> Bukkit.getScheduler().runTask(plugin, () -> {
                populateTimeRecords(records);
                player.openInventory(inventory);
            }));
        } else {
            plugin.getTopManager().getTopStatRecords(arena.getId(), category, fetchLimit).thenAccept(records ->
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        populateStatRecords(records);
                        player.openInventory(inventory);
                    }));
        }
    }

    private void populateChrome(int totalSize) {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        inventory.setItem(plugin.getGuiManager().getSlot(config, "back-button", 45),
                plugin.getGuiManager().getItem(config, "back-button"));
        inventory.setItem(plugin.getGuiManager().getSlot(config, "close-button", 49),
                plugin.getGuiManager().getItem(config, "close-button"));

        if (page > 0) {
            inventory.setItem(46, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.prev-page", player, "<yellow>Previous Page</yellow>")))
                    .build());
        }
        if ((page + 1) * ITEMS_PER_PAGE < totalSize) {
            inventory.setItem(52, new ItemBuilder(Material.ARROW)
                    .name(TextUtil.parse(plugin.getLanguageManager().getRawString("gui.next-page", player, "<yellow>Next Page</yellow>")))
                    .build());
        }

        inventory.setItem(47, buildCategoryButton(Material.CLOCK, "fastest", TopCategory.FASTEST_TIME));
        inventory.setItem(48, buildCategoryButton(Material.GOLDEN_APPLE, "partyfastest", TopCategory.PARTY_FASTEST_TIME));
        inventory.setItem(50, buildCategoryButton(Material.DIAMOND_SWORD, "kills", TopCategory.MOST_KILLS));
        inventory.setItem(51, buildCategoryButton(Material.NETHER_STAR, "clears", TopCategory.MOST_CLEARS));
    }

    @NotNull
    private ItemStack buildCategoryButton(@NotNull Material mat, @NotNull String key, @NotNull TopCategory target) {
        String label = plugin.getLanguageManager().getRawString("top.category-" + key, player, target.name());
        ItemBuilder builder = new ItemBuilder(mat).name(TextUtil.parse(label));
        if (this.category == target) {
            builder.glow(true);
        }
        return builder.build();
    }

    private void populateTimeRecords(@NotNull List<TopRecord> records) {
        populateChrome(records.size());
        ConfigurationSection recordItemSec = config != null ? config.getConfigurationSection("record-item") : null;
        int startIdx = page * ITEMS_PER_PAGE;
        int slotIdx = 0;

        for (int i = startIdx; i < records.size() && slotIdx < ITEMS_PER_PAGE; i++) {
            int slot = toContentSlot(slotIdx++);
            TopRecord record = records.get(i);
            String timeFormatted = TextUtil.formatTime(record.clearTimeSeconds());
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

            ItemStack item = recordItemSec != null
                    ? ItemBuilder.fromConfig(recordItemSec, placeholders).build()
                    : new ItemBuilder(rankMaterial(i)).name(TextUtil.parse("<yellow>#" + (i + 1) + " " + record.playerNames() + "</yellow>")).build();
            item.setType(rankMaterial(i));
            inventory.setItem(slot, item);
        }
    }

    private void populateStatRecords(@NotNull List<TopStatRecord> records) {
        populateChrome(records.size());
        int startIdx = page * ITEMS_PER_PAGE;
        int slotIdx = 0;
        String statFormat = plugin.getLanguageManager().getRawString("top.stat-entry", player,
                "<yellow>#<rank></yellow> <white><player></white> <gray>-</gray> <aqua><value></aqua>");

        for (int i = startIdx; i < records.size() && slotIdx < ITEMS_PER_PAGE; i++) {
            int slot = toContentSlot(slotIdx++);
            TopStatRecord rec = records.get(i);
            String display = TextUtil.replace(statFormat, Map.of(
                    "rank", String.valueOf(i + 1),
                    "player", rec.playerName(),
                    "value", String.valueOf(rec.value())
            ));
            inventory.setItem(slot, new ItemBuilder(rankMaterial(i)).name(TextUtil.parse(display)).build());
        }
    }

    private int toContentSlot(int idx) {
        int row = idx / 7;
        int col = idx % 7;
        return (row + 1) * 9 + (col + 1);
    }

    @NotNull
    private Material rankMaterial(int zeroIndex) {
        return switch (zeroIndex) {
            case 0 -> Material.GOLD_BLOCK;
            case 1 -> Material.IRON_BLOCK;
            case 2 -> Material.COPPER_BLOCK;
            default -> Material.COAL_BLOCK;
        };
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
        } else if (slot == 46 && page > 0) {
            new TopGUI(plugin, player, arena, category, page - 1).open();
        } else if (slot == 52) {
            new TopGUI(plugin, player, arena, category, page + 1).open();
        } else if (slot == 47) {
            new TopGUI(plugin, player, arena, TopCategory.FASTEST_TIME, 0).open();
        } else if (slot == 48) {
            new TopGUI(plugin, player, arena, TopCategory.PARTY_FASTEST_TIME, 0).open();
        } else if (slot == 50) {
            new TopGUI(plugin, player, arena, TopCategory.MOST_KILLS, 0).open();
        } else if (slot == 51) {
            new TopGUI(plugin, player, arena, TopCategory.MOST_CLEARS, 0).open();
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
