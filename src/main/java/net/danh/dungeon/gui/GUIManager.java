package net.danh.dungeon.gui;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GUIManager {

    private final Dungeon plugin;

    public GUIManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Nullable
    public FileConfiguration getGUIConfig(@NotNull String guiName, @Nullable Player player) {
        return plugin.getLanguageManager().getGUIConfig(guiName, player);
    }

    @NotNull
    public Component getTitle(@Nullable FileConfiguration config, @NotNull String defaultTitle, @NotNull Map<String, String> placeholders) {
        if (config == null) {
            return TextUtil.parse(defaultTitle, placeholders);
        }
        String raw = config.getString("title", defaultTitle);
        return TextUtil.parse(raw, placeholders);
    }

    public int getSize(@Nullable FileConfiguration config, int defaultSize) {
        if (config == null) {
            return defaultSize;
        }
        return config.getInt("size", defaultSize);
    }

    @NotNull
    public ItemStack getItem(@Nullable FileConfiguration config, @NotNull String itemKey) {
        return getItem(config, itemKey, Map.of());
    }

    @NotNull
    public ItemStack getItem(@Nullable FileConfiguration config, @NotNull String itemKey, @NotNull Map<String, String> placeholders) {
        if (config == null) {
            return new ItemStack(Material.AIR);
        }
        ConfigurationSection section = config.getConfigurationSection("items." + itemKey);
        if (section == null) {
            return new ItemStack(Material.AIR);
        }
        return ItemBuilder.fromConfig(section, placeholders).build();
    }

    public int getSlot(@Nullable FileConfiguration config, @NotNull String itemKey, int defaultSlot) {
        if (config == null) {
            return defaultSlot;
        }
        return config.getInt("items." + itemKey + ".slot", defaultSlot);
    }

    @NotNull
    public List<Integer> getSlots(@Nullable FileConfiguration config, @NotNull String itemKey) {
        if (config == null) {
            return List.of();
        }
        return config.getIntegerList("items." + itemKey + ".slots");
    }

    public void fillBorder(@NotNull Inventory inventory, @Nullable FileConfiguration config) {
        fillBorder(inventory, config, "border");
    }

    public void fillBorder(@NotNull Inventory inventory, @Nullable FileConfiguration config, @NotNull String borderKey) {
        if (config == null) {
            return;
        }
        ConfigurationSection section = config.getConfigurationSection("items." + borderKey);
        if (section == null) {
            return;
        }

        ItemStack item = ItemBuilder.fromConfig(section).build();
        List<Integer> slots = section.getIntegerList("slots");
        for (int slot : slots) {
            if (slot >= 0 && slot < inventory.getSize()) {
                inventory.setItem(slot, item);
            }
        }
    }
}
