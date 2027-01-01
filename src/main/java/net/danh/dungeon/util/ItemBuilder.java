package net.danh.dungeon.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ItemBuilder {

    private final ItemStack itemStack;
    private final ItemMeta meta;

    public static @NotNull ItemBuilder fromConfig(@Nullable ConfigurationSection section) {
        return fromConfig(section, Map.of());
    }

    public static @NotNull ItemBuilder fromConfig(@Nullable ConfigurationSection section, @NotNull Map<String, String> placeholders) {
        if (section == null) {
            return new ItemBuilder(Material.AIR);
        }

        String matName = section.getString("material", "STONE");
        Material mat = Material.matchMaterial(matName);
        if (mat == null) {
            mat = Material.STONE;
        }

        int amount = section.getInt("amount", 1);
        ItemBuilder builder = new ItemBuilder(mat, amount);

        String name = section.getString("name");
        if (name != null) {
            builder.name(TextUtil.parse(name, placeholders));
        }

        List<String> lore = section.getStringList("lore");
        if (!lore.isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String line : lore) {
                loreComponents.add(TextUtil.parse(line, placeholders));
            }
            builder.loreComponents(loreComponents);
        }

        if (section.getBoolean("glow", false)) {
            builder.glow(true);
        }

        if (section.contains("custom-model-data")) {
            builder.customModelData(section.getInt("custom-model-data"));
        }

        List<String> flagNames = section.getStringList("flags");
        for (String flagName : flagNames) {
            try {
                ItemFlag flag = ItemFlag.valueOf(flagName.toUpperCase());
                builder.addItemFlags(flag);
            } catch (IllegalArgumentException ignored) {
            }
        }

        return builder;
    }

    public ItemBuilder(@NotNull Material material) {
        this.itemStack = new ItemStack(material);
        this.meta = itemStack.getItemMeta();
    }

    public ItemBuilder(@NotNull Material material, int amount) {
        this.itemStack = new ItemStack(material, Math.max(1, amount));
        this.meta = itemStack.getItemMeta();
    }

    public ItemBuilder(@NotNull ItemStack itemStack) {
        this.itemStack = itemStack.clone();
        this.meta = this.itemStack.getItemMeta();
    }

    @NotNull
    public ItemBuilder amount(int amount) {
        itemStack.setAmount(Math.max(1, amount));
        return this;
    }

    @NotNull
    private static Component noItalic(@NotNull Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    @NotNull
    public ItemBuilder name(@Nullable String name) {
        if (meta != null && name != null) {
            meta.displayName(noItalic(TextUtil.parse(name)));
        }
        return this;
    }

    @NotNull
    public ItemBuilder name(@Nullable Component component) {
        if (meta != null && component != null) {
            meta.displayName(noItalic(component));
        }
        return this;
    }

    @NotNull
    public ItemBuilder lore(@Nullable List<String> loreLines) {
        if (meta != null && loreLines != null) {
            List<Component> parsed = new ArrayList<>();
            for (Component line : ComponentUtil.parseList(loreLines)) {
                parsed.add(noItalic(line));
            }
            meta.lore(parsed);
        }
        return this;
    }

    @NotNull
    public ItemBuilder loreComponents(@Nullable List<Component> loreComponents) {
        if (meta != null && loreComponents != null) {
            List<Component> parsed = new ArrayList<>();
            for (Component line : loreComponents) {
                parsed.add(noItalic(line));
            }
            meta.lore(parsed);
        }
        return this;
    }

    @NotNull
    public ItemBuilder appendLore(@NotNull List<String> loreLines) {
        if (meta != null && !loreLines.isEmpty()) {
            List<Component> currentLore = meta.lore();
            List<Component> components = currentLore != null ? new ArrayList<>(currentLore) : new ArrayList<>();
            for (String line : loreLines) {
                components.add(noItalic(TextUtil.parse(line)));
            }
            meta.lore(components);
        }
        return this;
    }

    @NotNull
    public ItemBuilder addEnchantment(@NotNull Enchantment enchantment, int level) {
        if (meta != null) {
            meta.addEnchant(enchantment, level, true);
        }
        return this;
    }

    @NotNull
    public ItemBuilder addEnchantments(@NotNull Map<Enchantment, Integer> enchantments) {
        if (meta != null) {
            for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
                meta.addEnchant(entry.getKey(), entry.getValue(), true);
            }
        }
        return this;
    }

    @NotNull
    public ItemBuilder addItemFlags(ItemFlag... flags) {
        if (meta != null) {
            meta.addItemFlags(flags);
        }
        return this;
    }

    @NotNull
    public ItemBuilder glow(boolean glow) {
        if (meta != null && glow) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        return this;
    }

    @NotNull
    public ItemBuilder customModelData(@Nullable Integer customModelData) {
        if (meta != null && customModelData != null) {
            meta.setCustomModelData(customModelData);
        }
        return this;
    }

    @NotNull
    public ItemBuilder skullOwner(@NotNull OfflinePlayer player) {
        if (meta instanceof SkullMeta skullMeta) {
            skullMeta.setOwningPlayer(player);
        }
        return this;
    }

    @NotNull
    public ItemStack build() {
        if (meta != null) {
            itemStack.setItemMeta(meta);
        }
        return itemStack;
    }
}
