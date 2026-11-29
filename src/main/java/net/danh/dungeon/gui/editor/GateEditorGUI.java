package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.RelativeVector;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class GateEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;

    public GateEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("editor_gates", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Gates - <arena_id></bold></gold>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        List<DungeonGate> gates = arena.getGates();
        for (int i = 0; i < gates.size() && i < 45; i++) {
            DungeonGate gate = gates.get(i);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("arena_id", arena.getId());
            placeholders.put("gate_id", gate.getId());
            placeholders.put("open_wave", String.valueOf(gate.getOpenAtWave()));
            placeholders.put("closed_material", gate.getClosedMaterial().name());
            placeholders.put("block_count", String.valueOf(gate.getAbsoluteBlocks().size() + gate.getRelativeBlocks().size()));

            String nameFormat = config != null ? config.getString("gate-format.name", "<yellow><bold><gate_id></bold></yellow>") : "<yellow><bold><gate_id></bold></yellow>";
            Component nameComp = TextUtil.parse(nameFormat, placeholders);

            List<Component> lore = new ArrayList<>();
            if (config != null) {
                for (String line : config.getStringList("gate-format.lore")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            ItemStack icon = new ItemBuilder(gate.getClosedMaterial())
                    .name(nameComp)
                    .loreComponents(lore)
                    .build();

            inventory.setItem(i, icon);
        }

        int addSlot = plugin.getGuiManager().getSlot(config, "add-gate", 49);
        inventory.setItem(addSlot, plugin.getGuiManager().getItem(config, "add-gate"));

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        ClickType click = event.getClick();

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        int addSlot = plugin.getGuiManager().getSlot(config, "add-gate", 49);

        if (slot == backSlot) {
            new ArenaSettingsEditorGUI(plugin, player, arena).open();
            return;
        }

        if (slot == addSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.gate-open-wave", input -> {
                try {
                    int waveNum = Integer.parseInt(input.trim());
                    String id = "gate_wave_" + waveNum;
                    DungeonGate newGate = new DungeonGate(id, waveNum, Material.IRON_BARS, new ArrayList<>(), new ArrayList<>());
                    Location loc = player.getLocation().getBlock().getLocation();
                    if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
                        Location origin = new Location(loc.getWorld(), 500000.0, 64.0, 500000.0);
                        newGate.getRelativeBlocks().add(RelativeVector.fromLocations(loc, origin));
                    } else {
                        newGate.getAbsoluteBlocks().add(loc);
                    }
                    arena.getGates().add(newGate);
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new GateEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot >= 0 && slot < arena.getGates().size()) {
            DungeonGate gate = arena.getGates().get(slot);
            if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                arena.getGates().remove(slot);
                plugin.getArenaManager().saveArena(arena);
                populate();
            } else {
                Block target = player.getTargetBlockExact(5);
                if (target != null && !target.getType().isAir()) {
                    Location blockLoc = target.getLocation();
                    if (arena.getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED) {
                        Location origin = new Location(blockLoc.getWorld(), 500000.0, 64.0, 500000.0);
                        gate.getRelativeBlocks().add(RelativeVector.fromLocations(blockLoc, origin));
                    } else {
                        gate.getAbsoluteBlocks().add(blockLoc);
                    }
                    plugin.getArenaManager().saveArena(arena);
                    populate();
                }
            }
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
