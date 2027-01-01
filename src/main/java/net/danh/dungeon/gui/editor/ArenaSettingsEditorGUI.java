package net.danh.dungeon.gui.editor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonRules;
import net.danh.dungeon.model.RelativeVector;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ArenaSettingsEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;

    public ArenaSettingsEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("editor_arena_settings", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<dark_purple><bold>Settings: <arena_id></bold></dark_purple>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("arena_id", arena.getId());
        placeholders.put("arena_name", arena.getDisplayName());
        placeholders.put("mode", arena.getInstanceMode().name());
        placeholders.put("status", arena.isEnabled() ? "<green>ENABLED</green>" : "<red>DISABLED</red>");
        placeholders.put("location", formatLoc(player, arena.getLobbyLocation()));
        placeholders.put("duration", String.valueOf(arena.getTimeLimitSeconds()));
        placeholders.put("minutes", String.valueOf(arena.getTimeLimitSeconds() / 60));
        placeholders.put("min_players", String.valueOf(arena.getMinPlayers()));
        placeholders.put("max_players", String.valueOf(arena.getMaxPlayers()));
        placeholders.put("lives", String.valueOf(arena.getLivesPerPlayer()));
        placeholders.put("wave_count", String.valueOf(arena.getWaves().size()));
        placeholders.put("gate_count", String.valueOf(arena.getGates().size()));
        int reqCount = arena.getRequirementsSection() != null ? arena.getRequirementsSection().getKeys(false).size() : 0;
        int rewardCount = arena.getRewardsSection() != null ? arena.getRewardsSection().getKeys(false).size() : 0;
        placeholders.put("req_count", String.valueOf(reqCount));
        placeholders.put("reward_count", String.valueOf(rewardCount));

        DungeonRules r = arena.getRules();
        placeholders.put("allow_break", r.allowBlockBreak() ? "<green>YES</green>" : "<red>NO</red>");
        placeholders.put("allow_place", r.allowBlockPlace() ? "<green>YES</green>" : "<red>NO</red>");
        placeholders.put("allow_pvp", r.allowPvP() ? "<green>YES</green>" : "<red>NO</red>");
        placeholders.put("keep_inv", r.keepInventoryOnDeath() ? "<green>YES</green>" : "<red>NO</red>");

        // Info & Toggle
        int infoSlot = plugin.getGuiManager().getSlot(config, "info-toggle", 4);
        ConfigurationSection infoSection = config != null ? config.getConfigurationSection("items.info-toggle") : null;
        if (infoSection != null) {
            String matName = arena.isEnabled() ? infoSection.getString("material-enabled", "LIME_DYE") : infoSection.getString("material-disabled", "GRAY_DYE");
            Material mat = Material.matchMaterial(matName);
            if (mat == null) mat = Material.LIME_DYE;
            ItemStack infoItem = ItemBuilder.fromConfig(infoSection, placeholders).build();
            infoItem.setType(mat);
            inventory.setItem(infoSlot, infoItem);
        }

        // Set Lobby
        placeholders.put("location", formatLoc(player, arena.getLobbyLocation()));
        setItem("set-lobby", 10, placeholders);

        // Set Start
        placeholders.put("location", formatLoc(player, arena.getStartLocation()));
        setItem("set-start", 11, placeholders);

        // Set Exit
        placeholders.put("location", formatLoc(player, arena.getExitLocation()));
        setItem("set-exit", 12, placeholders);

        // Submenus
        setItem("waves-editor", 14, placeholders);
        setItem("gates-editor", 15, placeholders);
        setItem("requirements-editor", 16, placeholders);
        setItem("rewards-editor", 28, placeholders);
        setItem("rules-editor", 29, placeholders);

        // Limits
        setItem("time-limit", 31, placeholders);
        setItem("player-limits", 32, placeholders);
        setItem("lives-per-player", 33, placeholders);

        // Studio actions (schematic mode)
        if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
            setItem("studio-tp", 21, placeholders);
            setItem("studio-save", 22, placeholders);
        }

        // Stages, Advanced YAML & Public visibility
        String stagesName = plugin.getLanguageManager().getRawString("editor.btn-stages", player, "<gold><bold>Stages & Actions</bold></gold>");
        String yamlName = plugin.getLanguageManager().getRawString("editor.btn-yaml", player, "<light_purple><bold>Advanced YAML Editor</bold></light_purple>");
        String pubName = plugin.getLanguageManager().getRawString(
                arena.isPublicArena() ? "editor.btn-public-yes" : "editor.btn-public-no", player,
                arena.isPublicArena() ? "<green>Public: YES</green>" : "<red>Public: NO</red>");

        inventory.setItem(23, new ItemBuilder(Material.BOOK)
                .name(TextUtil.parse(stagesName))
                .lore(List.of("<gray>Stages: <yellow>" + arena.getStages().size() + "</yellow>"))
                .build());
        inventory.setItem(24, new ItemBuilder(Material.COMMAND_BLOCK)
                .name(TextUtil.parse(yamlName))
                .build());
        inventory.setItem(25, new ItemBuilder(arena.isPublicArena() ? Material.ENDER_EYE : Material.ENDER_PEARL)
                .name(TextUtil.parse(pubName))
                .build());

        // Actions
        setItem("delete-arena", 49, placeholders);
        setItem("back-button", 45, placeholders);
    }

    private void setItem(String key, int defaultSlot, Map<String, String> placeholders) {
        int slot = plugin.getGuiManager().getSlot(config, key, defaultSlot);
        ItemStack item = plugin.getGuiManager().getItem(config, key, placeholders);
        inventory.setItem(slot, item);
    }

    private String formatLoc(@NotNull Player p, @Nullable Location loc) {
        if (loc == null || loc.getWorld() == null) {
            return "<red>Not Set</red>";
        }
        return loc.getWorld().getName() + " (" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")";
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        ClickType click = event.getClick();

        int infoSlot = plugin.getGuiManager().getSlot(config, "info-toggle", 4);
        int lobbySlot = plugin.getGuiManager().getSlot(config, "set-lobby", 10);
        int startSlot = plugin.getGuiManager().getSlot(config, "set-start", 11);
        int exitSlot = plugin.getGuiManager().getSlot(config, "set-exit", 12);
        int wavesSlot = plugin.getGuiManager().getSlot(config, "waves-editor", 14);
        int gatesSlot = plugin.getGuiManager().getSlot(config, "gates-editor", 15);
        int reqsSlot = plugin.getGuiManager().getSlot(config, "requirements-editor", 16);
        int rewardsSlot = plugin.getGuiManager().getSlot(config, "rewards-editor", 28);
        int rulesSlot = plugin.getGuiManager().getSlot(config, "rules-editor", 29);
        int timeSlot = plugin.getGuiManager().getSlot(config, "time-limit", 31);
        int playerLimitsSlot = plugin.getGuiManager().getSlot(config, "player-limits", 32);
        int livesSlot = plugin.getGuiManager().getSlot(config, "lives-per-player", 33);
        int studioTpSlot = plugin.getGuiManager().getSlot(config, "studio-tp", 21);
        int studioSaveSlot = plugin.getGuiManager().getSlot(config, "studio-save", 22);
        int deleteSlot = plugin.getGuiManager().getSlot(config, "delete-arena", 49);
        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);

        if (slot == infoSlot) {
            arena.setEnabled(!arena.isEnabled());
            plugin.getArenaManager().saveArena(arena);
            populate();
        } else if (slot == lobbySlot) {
            Location loc = player.getLocation();
            arena.setLobbyLocation(loc);
            if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
                Location origin = new Location(loc.getWorld(), 500000.0, 64.0, 500000.0);
                arena.setRelativeLobby(RelativeVector.fromLocations(loc, origin));
            }
            plugin.getArenaManager().saveArena(arena);
            plugin.getLanguageManager().sendMessage(player, "editor.set-lobby-success");
            populate();
        } else if (slot == startSlot) {
            Location loc = player.getLocation();
            arena.setStartLocation(loc);
            if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
                Location origin = new Location(loc.getWorld(), 500000.0, 64.0, 500000.0);
                arena.setRelativeStart(RelativeVector.fromLocations(loc, origin));
            }
            plugin.getArenaManager().saveArena(arena);
            plugin.getLanguageManager().sendMessage(player, "editor.set-start-success");
            populate();
        } else if (slot == exitSlot) {
            Location loc = player.getLocation();
            arena.setExitLocation(loc);
            plugin.getArenaManager().saveArena(arena);
            plugin.getLanguageManager().sendMessage(player, "editor.set-exit-success");
            populate();
        } else if (slot == wavesSlot) {
            new WaveListEditorGUI(plugin, player, arena).open();
        } else if (slot == gatesSlot) {
            new GateEditorGUI(plugin, player, arena).open();
        } else if (slot == reqsSlot) {
            new RequirementEditorGUI(plugin, player, arena).open();
        } else if (slot == rewardsSlot) {
            new RewardEditorGUI(plugin, player, arena).open();
        } else if (slot == rulesSlot) {
            DungeonRules current = arena.getRules();
            arena.setRules(new DungeonRules(
                    !current.allowBlockBreak(),
                    current.allowBlockPlace(),
                    current.allowPvP(),
                    current.keepInventoryOnDeath(),
                    current.allowHunger(),
                    current.saveAndRestoreInventory(),
                    current.blockEnderPearls(),
                    current.preventItemDropping(),
                    current.clearMobDrops()
            ));
            plugin.getArenaManager().saveArena(arena);
            populate();
        } else if (slot == timeSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.time-limit", input -> {
                try {
                    int seconds = Integer.parseInt(input.trim());
                    arena.setTimeLimitSeconds(Math.max(10, seconds));
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new ArenaSettingsEditorGUI(plugin, player, arena).open());
            });
        } else if (slot == playerLimitsSlot) {
            if (click.isRightClick()) {
                plugin.getEditorManager().requestChatInput(player, "editor.prompts.max-players", input -> {
                    try {
                        int max = Integer.parseInt(input.trim());
                        arena.setMaxPlayers(Math.max(arena.getMinPlayers(), max));
                        plugin.getArenaManager().saveArena(arena);
                    } catch (NumberFormatException e) {
                        plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                    }
                    Bukkit.getScheduler().runTask(plugin, () -> new ArenaSettingsEditorGUI(plugin, player, arena).open());
                });
            } else {
                plugin.getEditorManager().requestChatInput(player, "editor.prompts.min-players", input -> {
                    try {
                        int min = Integer.parseInt(input.trim());
                        arena.setMinPlayers(Math.min(arena.getMaxPlayers(), Math.max(1, min)));
                        plugin.getArenaManager().saveArena(arena);
                    } catch (NumberFormatException e) {
                        plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                    }
                    Bukkit.getScheduler().runTask(plugin, () -> new ArenaSettingsEditorGUI(plugin, player, arena).open());
                });
            }
        } else if (slot == livesSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.lives-per-player", input -> {
                try {
                    int lives = Integer.parseInt(input.trim());
                    arena.setLivesPerPlayer(Math.max(1, lives));
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new ArenaSettingsEditorGUI(plugin, player, arena).open());
            });
        } else if (slot == studioTpSlot && arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
            player.closeInventory();
            plugin.getEditorManager().setupStudioForAdmin(player, arena);
        } else if (slot == studioSaveSlot && arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
            plugin.getEditorManager().saveStudioSchematic(player, arena);
            populate();
        } else if (slot == 23) {
            new StageListEditorGUI(plugin, player, arena).open();
        } else if (slot == 24) {
            new AdvancedYamlEditorGUI(plugin, player, arena, "", 0,
                    () -> new ArenaSettingsEditorGUI(plugin, player, arena).open()).open();
        } else if (slot == 25) {
            arena.setPublicArena(!arena.isPublicArena());
            plugin.getArenaManager().saveArena(arena);
            populate();
        } else if (slot == deleteSlot) {
            plugin.getArenaManager().removeArena(arena.getId());
            plugin.getLanguageManager().sendMessage(player, "editor.arena-deleted", Map.of("id", arena.getId()));
            new ArenaListEditorGUI(plugin, player, 0).open();
        } else if (slot == backSlot) {
            new ArenaListEditorGUI(plugin, player, 0).open();
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
