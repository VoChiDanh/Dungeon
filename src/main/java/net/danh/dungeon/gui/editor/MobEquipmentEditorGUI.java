package net.danh.dungeon.gui.editor;

import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonWave;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MobEquipmentEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final DungeonWave wave;
    private final int mobIndex;
    private final Inventory inventory;
    private final FileConfiguration config;

    private int slotHelmet = 10;
    private int slotChest = 19;
    private int slotLegs = 28;
    private int slotBoots = 37;
    private int slotMainHand = 13;
    private int slotOffHand = 14;

    public MobEquipmentEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, @NotNull DungeonWave wave, int mobIndex) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.wave = wave;
        this.mobIndex = mobIndex;
        this.config = plugin.getGuiManager().getGUIConfig("editor_mob_equipment", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Mob Equipment - <arena_id></bold></gold>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);

        if (config != null) {
            slotHelmet = config.getInt("slots.helmet", 10);
            slotChest = config.getInt("slots.chestplate", 19);
            slotLegs = config.getInt("slots.leggings", 28);
            slotBoots = config.getInt("slots.boots", 37);
            slotMainHand = config.getInt("slots.main-hand", 13);
            slotOffHand = config.getInt("slots.off-hand", 14);
        }

        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        if (mobIndex < wave.getMobs().size()) {
            DungeonMobSpec mob = wave.getMobs().get(mobIndex);
            if (mob.helmet() != null) inventory.setItem(slotHelmet, mob.helmet().clone());
            if (mob.chestplate() != null) inventory.setItem(slotChest, mob.chestplate().clone());
            if (mob.leggings() != null) inventory.setItem(slotLegs, mob.leggings().clone());
            if (mob.boots() != null) inventory.setItem(slotBoots, mob.boots().clone());
            if (mob.mainHand() != null) inventory.setItem(slotMainHand, mob.mainHand().clone());
            if (mob.offHand() != null) inventory.setItem(slotOffHand, mob.offHand().clone());
        }

        int saveSlot = plugin.getGuiManager().getSlot(config, "save-button", 49);
        inventory.setItem(saveSlot, plugin.getGuiManager().getItem(config, "save-button"));

        int clearSlot = plugin.getGuiManager().getSlot(config, "clear-button", 51);
        inventory.setItem(clearSlot, plugin.getGuiManager().getItem(config, "clear-button"));

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();

        if (slot == slotHelmet || slot == slotChest || slot == slotLegs || slot == slotBoots
                || slot == slotMainHand || slot == slotOffHand) {
            event.setCancelled(false);
            return;
        }

        event.setCancelled(true);

        int saveSlot = plugin.getGuiManager().getSlot(config, "save-button", 49);
        int clearSlot = plugin.getGuiManager().getSlot(config, "clear-button", 51);
        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);

        if (slot == backSlot) {
            new MobEditorGUI(plugin, player, arena, wave, mobIndex).open();
            return;
        }

        if (slot == clearSlot) {
            inventory.setItem(slotHelmet, null);
            inventory.setItem(slotChest, null);
            inventory.setItem(slotLegs, null);
            inventory.setItem(slotBoots, null);
            inventory.setItem(slotMainHand, null);
            inventory.setItem(slotOffHand, null);
            return;
        }

        if (slot == saveSlot) {
            saveEquipment();
            plugin.getArenaManager().saveArena(arena);
            new MobEditorGUI(plugin, player, arena, wave, mobIndex).open();
        }
    }

    private void saveEquipment() {
        if (mobIndex >= wave.getMobs().size()) return;
        DungeonMobSpec mob = wave.getMobs().get(mobIndex);

        ItemStack helm = inventory.getItem(slotHelmet);
        ItemStack chest = inventory.getItem(slotChest);
        ItemStack legs = inventory.getItem(slotLegs);
        ItemStack boots = inventory.getItem(slotBoots);
        ItemStack mainH = inventory.getItem(slotMainHand);
        ItemStack offH = inventory.getItem(slotOffHand);

        DungeonMobSpec updated = new DungeonMobSpec(mob.providerId(), mob.entityType(), mob.customName(), mob.externalMobId(),
                mob.maxHealth(), mob.attackDamage(), mob.movementSpeed(), mob.amount(),
                cleanItem(helm), cleanItem(chest), cleanItem(legs), cleanItem(boots), cleanItem(mainH), cleanItem(offH));

        wave.getMobs().set(mobIndex, updated);
    }

    private @Nullable ItemStack cleanItem(@Nullable ItemStack item) {
        return (item != null && !item.getType().isAir()) ? item.clone() : null;
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
