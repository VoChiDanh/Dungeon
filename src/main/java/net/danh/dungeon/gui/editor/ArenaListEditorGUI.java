package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ArenaListEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final int page;
    private final Inventory inventory;
    private final List<DungeonArena> arenaList;
    private final FileConfiguration config;

    public ArenaListEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, int page) {
        this.plugin = plugin;
        this.player = player;
        this.page = Math.max(0, page);
        this.config = plugin.getGuiManager().getGUIConfig("editor_arena_list", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Arena Manager (Editor)</bold></gold>", Map.of("page", String.valueOf(this.page + 1)));
        this.inventory = Bukkit.createInventory(this, size, title);
        this.arenaList = new ArrayList<>(plugin.getArenaManager().getAllArenas());
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        int pageSize = 45;
        int start = page * pageSize;
        int end = Math.min(start + pageSize, arenaList.size());

        for (int i = start; i < end; i++) {
            DungeonArena arena = arenaList.get(i);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("arena_id", arena.getId());
            placeholders.put("arena_name", arena.getDisplayName());
            placeholders.put("mode", arena.getInstanceMode().name());
            placeholders.put("status", arena.isEnabled() ? "<green>ENABLED</green>" : "<red>DISABLED</red>");
            placeholders.put("wave_count", String.valueOf(arena.getWaves().size()));

            String nameFormat = config != null ? config.getString("arena-format.name", "<yellow><bold>" + arena.getId() + "</bold></yellow>") : "<yellow><bold>" + arena.getId() + "</bold></yellow>";
            Component nameComp = TextUtil.parse(nameFormat, placeholders);

            List<Component> lore = new ArrayList<>();
            if (config != null) {
                for (String line : config.getStringList("arena-format.lore")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            ItemStack icon = new ItemBuilder(arena.getIcon())
                    .name(nameComp)
                    .loreComponents(lore)
                    .build();

            inventory.setItem(i - start, icon);
        }

        if (page > 0) {
            int prevSlot = plugin.getGuiManager().getSlot(config, "previous-page", 45);
            inventory.setItem(prevSlot, plugin.getGuiManager().getItem(config, "previous-page", Map.of("page", String.valueOf(page))));
        }

        if (end < arenaList.size()) {
            int nextSlot = plugin.getGuiManager().getSlot(config, "next-page", 53);
            inventory.setItem(nextSlot, plugin.getGuiManager().getItem(config, "next-page", Map.of("page", String.valueOf(page + 2))));
        }

        int createWorldSlot = plugin.getGuiManager().getSlot(config, "create-world-arena", 48);
        inventory.setItem(createWorldSlot, plugin.getGuiManager().getItem(config, "create-world-arena"));

        int createSchemSlot = plugin.getGuiManager().getSlot(config, "create-schematic-arena", 50);
        inventory.setItem(createSchemSlot, plugin.getGuiManager().getItem(config, "create-schematic-arena"));

        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 49);
        inventory.setItem(closeSlot, plugin.getGuiManager().getItem(config, "close-button"));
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
        int createWorldSlot = plugin.getGuiManager().getSlot(config, "create-world-arena", 48);
        int createSchemSlot = plugin.getGuiManager().getSlot(config, "create-schematic-arena", 50);

        if (slot == closeSlot) {
            player.closeInventory();
            return;
        }

        if (slot == prevSlot && page > 0) {
            new ArenaListEditorGUI(plugin, player, page - 1).open();
            return;
        }

        if (slot == nextSlot && (page + 1) * 45 < arenaList.size()) {
            new ArenaListEditorGUI(plugin, player, page + 1).open();
            return;
        }

        if (slot == createWorldSlot) {
            promptCreateArena(DungeonInstanceMode.WORLD_BASED);
            return;
        }

        if (slot == createSchemSlot) {
            promptCreateArena(DungeonInstanceMode.SCHEMATIC_BASED);
            return;
        }

        int pageSize = 45;
        int index = page * pageSize + slot;
        if (slot >= 0 && slot < pageSize && index < arenaList.size()) {
            DungeonArena arena = arenaList.get(index);
            if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
                plugin.getArenaManager().removeArena(arena.getId());
                plugin.getLanguageManager().sendMessage(player, "editor.arena-deleted", Map.of("id", arena.getId()));
                new ArenaListEditorGUI(plugin, player, page).open();
            } else {
                new ArenaSettingsEditorGUI(plugin, player, arena).open();
            }
        }
    }

    private void promptCreateArena(@NotNull DungeonInstanceMode mode) {
        String prompt = plugin.getLanguageManager().getMessage("editor.prompts.arena-display-name", player).toString();
        plugin.getEditorManager().requestChatInput(player, "editor.prompts.arena-display-name", input -> {
            String id = input.trim().toLowerCase().replace(" ", "_");
            if (plugin.getArenaManager().getArena(id).isPresent()) {
                plugin.getLanguageManager().sendMessage(player, "editor.arena-created", Map.of("id", id, "mode", mode.name()));
                return;
            }
            DungeonArena newArena = new DungeonArena(id);
            newArena.setInstanceMode(mode);
            plugin.getArenaManager().registerArena(newArena);
            plugin.getLanguageManager().sendMessage(player, "editor.arena-created", Map.of("id", id, "mode", mode.name()));

            if (mode == DungeonInstanceMode.SCHEMATIC_BASED) {
                Bukkit.getScheduler().runTask(plugin, () -> plugin.getEditorManager().setupStudioForAdmin(player, newArena));
            } else {
                Bukkit.getScheduler().runTask(plugin, () -> new ArenaSettingsEditorGUI(plugin, player, newArena).open());
            }
        });
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
