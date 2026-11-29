package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonWave;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class MobEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final DungeonWave wave;
    private final Inventory inventory;
    private final FileConfiguration config;

    public MobEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, @NotNull DungeonWave wave) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.wave = wave;
        this.config = plugin.getGuiManager().getGUIConfig("editor_mobs", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Map<String, String> titlePlaceholders = Map.of(
                "arena_id", arena.getId(),
                "wave_number", String.valueOf(wave.getWaveNumber())
        );
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Mobs - Wave #<wave_number></bold></gold>", titlePlaceholders);
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    public MobEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, @NotNull DungeonWave wave, int ignoredIndex) {
        this(plugin, player, arena, wave);
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        List<DungeonMobSpec> mobs = wave.getMobs();
        for (int i = 0; i < mobs.size() && i < 45; i++) {
            DungeonMobSpec mob = mobs.get(i);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("arena_id", arena.getId());
            placeholders.put("wave_number", String.valueOf(wave.getWaveNumber()));
            placeholders.put("provider", mob.providerId());
            placeholders.put("mob_type", mob.entityType() != null ? mob.entityType().name() : (mob.externalMobId() != null ? mob.externalMobId() : "CUSTOM"));
            placeholders.put("display_name", mob.customName() != null ? mob.customName() : "Mob #" + (i + 1));
            placeholders.put("amount", String.valueOf(mob.amount()));
            placeholders.put("health", String.valueOf(mob.maxHealth()));
            placeholders.put("damage", String.valueOf(mob.attackDamage()));
            placeholders.put("speed", String.format("%.2f", mob.movementSpeed()));

            String nameFormat = config != null ? config.getString("mob-format.name", "<yellow><bold><mob_type></bold></yellow>") : "<yellow><bold><mob_type></bold></yellow>";
            Component nameComp = TextUtil.parse(nameFormat, placeholders);

            List<Component> lore = new ArrayList<>();
            if (config != null) {
                for (String line : config.getStringList("mob-format.lore")) {
                    lore.add(TextUtil.parse(line, placeholders));
                }
            }

            Material iconMat = Material.ZOMBIE_HEAD;
            if (mob.entityType() == EntityType.SKELETON) iconMat = Material.SKELETON_SKULL;
            else if (mob.entityType() == EntityType.WITHER_SKELETON) iconMat = Material.WITHER_SKELETON_SKULL;
            else if (mob.entityType() == EntityType.CREEPER) iconMat = Material.CREEPER_HEAD;
            else if (mob.providerId().equalsIgnoreCase("MYTHICMOBS")) iconMat = Material.WITHER_SKELETON_SKULL;

            ItemStack icon = new ItemBuilder(iconMat)
                    .name(nameComp)
                    .loreComponents(lore)
                    .build();

            inventory.setItem(i, icon);
        }

        int addVanillaSlot = plugin.getGuiManager().getSlot(config, "add-vanilla-mob", 48);
        inventory.setItem(addVanillaSlot, plugin.getGuiManager().getItem(config, "add-vanilla-mob"));

        int addMythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-mob", 50);
        inventory.setItem(addMythicSlot, plugin.getGuiManager().getItem(config, "add-mythic-mob"));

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
        int addVanillaSlot = plugin.getGuiManager().getSlot(config, "add-vanilla-mob", 48);
        int addMythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-mob", 50);

        if (slot == backSlot) {
            new WaveDetailEditorGUI(plugin, player, arena, wave).open();
            return;
        }

        if (slot == addVanillaSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.mob-type-vanilla", input -> {
                EntityType type;
                try {
                    type = EntityType.valueOf(input.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    type = EntityType.ZOMBIE;
                }
                DungeonMobSpec newMob = DungeonMobSpec.vanillaDefault(type, 4);
                wave.getMobs().add(newMob);
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new MobEditorGUI(plugin, player, arena, wave).open());
            });
            return;
        }

        if (slot == addMythicSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.mob-type-mythic", input -> {
                String mythicId = input.trim();
                DungeonMobSpec newMob = new DungeonMobSpec("MYTHICMOBS", null, mythicId, mythicId, 50.0, 5.0, 0.25, 2, null, null, null, null, null, null);
                wave.getMobs().add(newMob);
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new MobEditorGUI(plugin, player, arena, wave).open());
            });
            return;
        }

        if (slot >= 0 && slot < wave.getMobs().size()) {
            if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                wave.getMobs().remove(slot);
                plugin.getArenaManager().saveArena(arena);
                populate();
            } else {
                new MobEquipmentEditorGUI(plugin, player, arena, wave, slot).open();
            }
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
