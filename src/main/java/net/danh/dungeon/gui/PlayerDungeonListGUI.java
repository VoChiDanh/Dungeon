package net.danh.dungeon.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ComponentUtil;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class PlayerDungeonListGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final Inventory inventory;
    private final List<DungeonArena> arenaList;
    private final FileConfiguration config;
    private int page = 0;

    public PlayerDungeonListGUI(@NotNull Dungeon plugin, @NotNull Player player) {
        this(plugin, player, 0);
    }

    public PlayerDungeonListGUI(@NotNull Dungeon plugin, @NotNull Player player, int page) {
        this.plugin = plugin;
        this.player = player;
        this.page = page;
        this.config = plugin.getGuiManager().getGUIConfig("player_dungeon_list", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gradient:#ffaa00:#ff5555><bold>Dungeon Selection</bold></gradient>", Map.of("page", String.valueOf(page + 1)));
        this.inventory = Bukkit.createInventory(this, size, title);
        this.arenaList = new ArrayList<>();
        populate();
    }

    private void populate() {
        inventory.clear();
        arenaList.clear();

        for (DungeonArena arena : plugin.getArenaManager().getAllArenas()) {
            if (arena.isEnabled()) {
                arenaList.add(arena);
            }
        }

        plugin.getGuiManager().fillBorder(inventory, config);

        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 49);
        inventory.setItem(closeSlot, plugin.getGuiManager().getItem(config, "close-button"));

        int maxPerPage = 45;
        int startIndex = page * maxPerPage;
        int endIndex = Math.min(startIndex + maxPerPage, arenaList.size());

        if (page > 0) {
            int prevSlot = plugin.getGuiManager().getSlot(config, "previous-page", 45);
            inventory.setItem(prevSlot, plugin.getGuiManager().getItem(config, "previous-page", Map.of("page", String.valueOf(page))));
        }

        if (endIndex < arenaList.size()) {
            int nextSlot = plugin.getGuiManager().getSlot(config, "next-page", 53);
            inventory.setItem(nextSlot, plugin.getGuiManager().getItem(config, "next-page", Map.of("page", String.valueOf(page + 2))));
        }

        int slot = 0;
        for (int i = startIndex; i < endIndex; i++) {
            DungeonArena arena = arenaList.get(i);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("arena_id", arena.getId());
            placeholders.put("arena_name", arena.getDisplayName());
            placeholders.put("duration", String.valueOf(arena.getTimeLimitSeconds() / 60));
            placeholders.put("min_players", String.valueOf(arena.getMinPlayers()));
            placeholders.put("max_players", String.valueOf(arena.getMaxPlayers()));
            placeholders.put("lives", String.valueOf(arena.getLivesPerPlayer()));
            placeholders.put("waves", String.valueOf(arena.getWaves().size()));

            String nameFormat = config != null ? config.getString("arena-format.name", arena.getDisplayName()) : arena.getDisplayName();
            Component displayName = TextUtil.parse(nameFormat, placeholders);

            List<Component> lore = new ArrayList<>();
            if (config != null) {
                for (String line : config.getStringList("arena-format.lore-header")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            for (String desc : arena.getDescription()) {
                lore.add(TextUtil.parse(desc, placeholders));
            }

            if (config != null) {
                for (String line : config.getStringList("arena-format.lore-footer")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            ItemStack icon = new ItemBuilder(arena.getIcon())
                    .name(displayName)
                    .loreComponents(lore)
                    .build();

            inventory.setItem(slot++, icon);
        }
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 49);
        int prevSlot = plugin.getGuiManager().getSlot(config, "previous-page", 45);
        int nextSlot = plugin.getGuiManager().getSlot(config, "next-page", 53);

        if (slot == closeSlot) {
            player.closeInventory();
            return;
        }

        if (slot == prevSlot && page > 0) {
            new PlayerDungeonListGUI(plugin, player, page - 1).open();
            return;
        }

        int maxPerPage = 45;
        if (slot == nextSlot && (page + 1) * maxPerPage < arenaList.size()) {
            new PlayerDungeonListGUI(plugin, player, page + 1).open();
            return;
        }

        int index = page * maxPerPage + slot;
        if (slot >= 0 && slot < maxPerPage && index < arenaList.size()) {
            DungeonArena arena = arenaList.get(index);
            player.closeInventory();
            plugin.getSessionManager().joinSession(player, arena);
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
