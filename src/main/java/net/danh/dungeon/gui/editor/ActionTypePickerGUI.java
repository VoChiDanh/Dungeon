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
            case "TELEPORT" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".sound", "entity.enderman.teleport");
            }
            case "CHECKPOINT" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".radius", 3.0);
                cfg.set(path + ".sound", "entity.player.levelup");
                cfg.set(path + ".particle", "TOTEM_OF_UNDYING");
            }
            case "JUMP_STAGE" -> cfg.set(path + ".target_stage", 2);
            case "BRANCHING_PATH" -> {
                cfg.set(path + ".path_a_loc", "0,64,0");
                cfg.set(path + ".path_b_loc", "10,64,10");
                cfg.set(path + ".stage_a", 2);
                cfg.set(path + ".stage_b", 3);
                cfg.set(path + ".radius", 3.0);
            }
            case "SPAWN_WAVE" -> {
                cfg.set(path + ".mob", "ZOMBIE");
                cfg.set(path + ".amount", 5);
                cfg.set(path + ".scale_with_party", true);
                cfg.set(path + ".locations", List.of("0,64,0"));
            }
            case "MYTHIC_WAVE" -> {
                cfg.set(path + ".mob", "SkeletonKing");
                cfg.set(path + ".amount", 1);
                cfg.set(path + ".level", 1);
                cfg.set(path + ".scale_with_party", false);
                cfg.set(path + ".locations", List.of("0,64,0"));
            }
            case "RANDOM_WAVE" -> {
                cfg.set(path + ".amount", 6);
                cfg.set(path + ".scale_with_party", true);
                cfg.set(path + ".random_mobs", List.of("VANILLA:ZOMBIE:50", "VANILLA:SKELETON:50"));
                cfg.set(path + ".locations", List.of("0,64,0"));
            }
            case "BOSS_BATTLE" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".mob", "WITHER_SKELETON");
                cfg.set(path + ".custom_name", "<red><bold>Dungeon Boss</bold></red>");
                cfg.set(path + ".base_health", 500.0);
                cfg.set(path + ".scale_health_per_player", 150.0);
                cfg.set(path + ".bar_color", "RED");
                cfg.set(path + ".bar_style", "SOLID");
                cfg.set(path + ".enrage_time", 120);
            }
            case "UNLOCK_DOOR" -> {
                cfg.set(path + ".key_id", "gate_key");
                cfg.set(path + ".trigger", "0,64,0");
                cfg.set(path + ".corner1", "-1,64,0");
                cfg.set(path + ".corner2", "1,67,0");
                cfg.set(path + ".particle", "SOUL_FIRE_FLAME");
            }
            case "BREAK_WALL" -> {
                cfg.set(path + ".trigger", "0,64,0");
                cfg.set(path + ".corner1", "-1,64,0");
                cfg.set(path + ".corner2", "1,67,0");
            }
            case "LEVER_PUZZLE" -> {
                cfg.set(path + ".levers", List.of("0,64,0", "2,64,0", "4,64,0"));
                cfg.set(path + ".fail_time_penalty", 5);
            }
            case "LOOT_CHEST" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".per_player", false);
                cfg.set(path + ".required_key", "NONE");
                cfg.set(path + ".items.13", "DIAMOND:3");
            }
            case "CONTROL_ZONE" -> {
                cfg.set(path + ".center", "0,64,0");
                cfg.set(path + ".start_radius", 10.0);
                cfg.set(path + ".end_radius", 3.0);
                cfg.set(path + ".required_time", 20);
                cfg.set(path + ".mob", "ZOMBIE");
                cfg.set(path + ".mob_interval", 60);
            }
            case "DAMAGE_ZONE" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".radius", 5.0);
                cfg.set(path + ".damage", 4.0);
                cfg.set(path + ".interval", 20);
                cfg.set(path + ".duration", 200);
                cfg.set(path + ".particle", "CAMPFIRE_COSY_SMOKE");
            }
            case "PROJECTILE_TRAP" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".direction", "0,-1,0");
                cfg.set(path + ".projectile_type", "ARROW");
                cfg.set(path + ".interval", 20);
                cfg.set(path + ".speed", 1.5);
                cfg.set(path + ".duration", 200);
            }
            case "DEFEND_CORE" -> {
                cfg.set(path + ".location", "0,64,0");
                cfg.set(path + ".core_type", "IRON_GOLEM");
                cfg.set(path + ".core_name", "<aqua><bold>Sacred Core</bold></aqua>");
                cfg.set(path + ".core_health", 500.0);
                cfg.set(path + ".duration", 600);
                cfg.set(path + ".attacker_mob", "ZOMBIE");
                cfg.set(path + ".attacker_amount", 3);
                cfg.set(path + ".attacker_interval", 100);
            }
            case "ESCORT_NPC" -> {
                cfg.set(path + ".entity_type", "VILLAGER");
                cfg.set(path + ".custom_name", "<green>VIP Escort</green>");
                cfg.set(path + ".max_health", 100.0);
                cfg.set(path + ".start_location", "0,64,0");
                cfg.set(path + ".target_location", "20,64,20");
                cfg.set(path + ".speed", 1.0);
                cfg.set(path + ".success_radius", 4.0);
                cfg.set(path + ".attacker_mob", "ZOMBIE");
                cfg.set(path + ".attacker_amount", 2);
                cfg.set(path + ".attacker_interval", 100);
            }
            case "NPC_INTERACTION" -> {
                cfg.set(path + ".entity_type", "VILLAGER");
                cfg.set(path + ".custom_name", "<yellow>Dungeon Guide</yellow>");
                cfg.set(path + ".npc_location", "0,64,0");
                cfg.set(path + ".dialogue_lines", List.of("<yellow>[NPC]</yellow> <white>Hello, <player>!</white>"));
                cfg.set(path + ".message_scope", "PLAYER");
                cfg.set(path + ".required_item", "NONE");
                cfg.set(path + ".reward_item", "NONE");
                cfg.set(path + ".fail_on_npc_death", true);
            }
            case "CINEMATIC_DIALOGUE" -> cfg.set(path + ".frames",
                    List.of("40;<gold><bold>Boss</bold></gold>;<white>Welcome...;<gold>[Boss] Welcome...;entity.villager.trade"));
            case "BUFF" -> {
                cfg.set(path + ".effect_type", "SPEED");
                cfg.set(path + ".duration", 200);
                cfg.set(path + ".amplifier", 1);
            }
            case "GIVE_ITEM" -> {
                cfg.set(path + ".item_data", "DIAMOND:1");
                cfg.set(path + ".receive_message", "<green>You received an item!</green>");
            }
            case "PLAY_SOUND" -> cfg.set(path + ".sound_name", "entity.player.levelup");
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
