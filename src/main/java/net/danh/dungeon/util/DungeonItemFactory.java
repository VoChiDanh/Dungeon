package net.danh.dungeon.util;

import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonItemFactory {

    public static final String TYPE_LIFE_CRYSTAL = "LIFE_CRYSTAL";
    public static final String TYPE_COOLDOWN_RESET = "COOLDOWN_RESET";
    public static final String TYPE_COOLDOWN_REDUCE = "COOLDOWN_REDUCE";
    public static final String TYPE_DUNGEON_KEY = "DUNGEON_KEY";

    private final NamespacedKey itemTypeKey;
    private final NamespacedKey itemValueKey;
    private final Dungeon plugin;

    public DungeonItemFactory(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.itemTypeKey = new NamespacedKey(plugin, "dungeon_item_type");
        this.itemValueKey = new NamespacedKey(plugin, "dungeon_item_value");
    }

    @NotNull
    public ItemStack createLifeCrystal(int amount) {
        return buildConfiguredItem("items.life-crystal", Material.NETHER_STAR, TYPE_LIFE_CRYSTAL, "1", amount, Map.of());
    }

    @NotNull
    public ItemStack createCooldownResetTicket(int amount) {
        return buildConfiguredItem("items.cooldown-reset", Material.PAPER, TYPE_COOLDOWN_RESET, "0", amount, Map.of());
    }

    @NotNull
    public ItemStack createCooldownReduceTicket(int seconds, int amount) {
        return buildConfiguredItem("items.cooldown-reduce", Material.CLOCK, TYPE_COOLDOWN_REDUCE,
                String.valueOf(Math.max(1, seconds)), amount,
                Map.of("seconds", String.valueOf(Math.max(1, seconds))));
    }

    @NotNull
    public ItemStack createDungeonKey(@NotNull String keyId, int amount) {
        return buildConfiguredItem("items.dungeon-key", Material.TRIPWIRE_HOOK, TYPE_DUNGEON_KEY,
                keyId, amount, Map.of("key_id", keyId));
    }

    @NotNull
    private ItemStack buildConfiguredItem(
            @NotNull String path,
            @NotNull Material fallbackMat,
            @NotNull String typeTag,
            @NotNull String valueTag,
            int amount,
            @NotNull Map<String, String> placeholders
    ) {
        ConfigurationSection sec = plugin.getConfigManager().getRawConfig().getConfigurationSection(path);
        Material mat = fallbackMat;
        String name = typeTag;
        List<String> lore = List.of();
        if (sec != null) {
            Material parsed = Material.matchMaterial(sec.getString("material", fallbackMat.name()));
            if (parsed != null) {
                mat = parsed;
            }
            name = sec.getString("name", typeTag);
            lore = sec.getStringList("lore");
        }

        ItemStack item = new ItemBuilder(mat, Math.max(1, amount))
                .name(TextUtil.parse(name, placeholders))
                .loreComponents(ComponentUtil.parseList(lore, placeholders))
                .build();

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(itemTypeKey, PersistentDataType.STRING, typeTag);
            pdc.set(itemValueKey, PersistentDataType.STRING, valueTag);
            item.setItemMeta(meta);
        }
        return item;
    }

    @Nullable
    public String getItemType(@Nullable ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(itemTypeKey, PersistentDataType.STRING);
    }

    @Nullable
    public String getItemValue(@Nullable ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(itemValueKey, PersistentDataType.STRING);
    }

    public boolean isLifeCrystal(@Nullable ItemStack item) {
        return TYPE_LIFE_CRYSTAL.equals(getItemType(item));
    }

    public boolean isDungeonKey(@Nullable ItemStack item, @NotNull String keyId) {
        if (!TYPE_DUNGEON_KEY.equals(getItemType(item))) {
            return false;
        }
        String val = getItemValue(item);
        return val != null && val.equalsIgnoreCase(keyId);
    }
}
