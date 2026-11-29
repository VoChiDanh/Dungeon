package net.danh.dungeon.gui;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.SoundUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class LootChestGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;
    private final Set<Integer> activeLootSlots = new HashSet<>();

    public LootChestGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena, @NotNull String rank) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("loot_chest", player);
        int size = plugin.getGuiManager().getSize(config, 27);
        Component title = plugin.getGuiManager().getTitle(config, arena.getDisplayName(),
                Map.of("arena", arena.getDisplayName(), "rank", rank));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        activeLootSlots.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        int claimAllSlot = plugin.getGuiManager().getSlot(config, "claim-all-button", 22);
        inventory.setItem(claimAllSlot, plugin.getGuiManager().getItem(config, "claim-all-button"));

        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 26);
        inventory.setItem(closeSlot, plugin.getGuiManager().getItem(config, "close-button"));

        ConfigurationSection lootSec = arena.getLootChestSection();
        if (lootSec == null) {
            return;
        }

        ConfigurationSection itemsSec = lootSec.getConfigurationSection("items");
        if (itemsSec == null) {
            return;
        }

        List<Integer> lootSlots = config.getIntegerList("loot-slots");
        if (lootSlots.isEmpty()) {
            lootSlots = List.of(10, 11, 12, 13, 14, 15, 16);
        }

        int slotIndex = 0;
        for (String key : itemsSec.getKeys(false)) {
            if (slotIndex >= lootSlots.size()) {
                break;
            }
            ConfigurationSection itemSec = itemsSec.getConfigurationSection(key);
            if (itemSec == null) {
                continue;
            }

            double chance = itemSec.getDouble("chance", 1.0);
            if (ThreadLocalRandom.current().nextDouble() > chance) {
                continue;
            }

            ItemStack item;
            if (itemSec.isItemStack("item")) {
                item = itemSec.getItemStack("item");
            } else {
                item = ItemBuilder.fromConfig(itemSec, Map.of()).build();
            }

            if (item != null && !item.getType().isAir()) {
                int targetSlot = lootSlots.get(slotIndex++);
                inventory.setItem(targetSlot, item);
                activeLootSlots.add(targetSlot);
            }
        }
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        int slot = event.getRawSlot();

        int claimAllSlot = plugin.getGuiManager().getSlot(config, "claim-all-button", 22);
        int closeSlot = plugin.getGuiManager().getSlot(config, "close-button", 26);

        if (slot == closeSlot) {
            player.closeInventory();
            return;
        }

        if (slot == claimAllSlot) {
            for (int lootSlot : Set.copyOf(activeLootSlots)) {
                claimSlotItem(lootSlot);
            }
            SoundUtil.playSound(player, plugin.getConfigManager().getSoundWaveComplete());
            player.closeInventory();
            return;
        }

        if (activeLootSlots.contains(slot)) {
            claimSlotItem(slot);
            SoundUtil.playSound(player, plugin.getConfigManager().getSoundWaveComplete());
        }
    }

    private void claimSlotItem(int slot) {
        ItemStack item = inventory.getItem(slot);
        if (item == null || item.getType().isAir()) {
            activeLootSlots.remove(slot);
            return;
        }
        inventory.setItem(slot, null);
        activeLootSlots.remove(slot);

        HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
