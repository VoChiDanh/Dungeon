package net.danh.dungeon.hook.mmoitems;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MMOItemRewardProvider implements RewardProvider {

    @Override
    @NotNull
    public String getId() {
        return "MMOITEM";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        ItemStack item = buildMMOItem(config);
        if (item == null) {
            return;
        }
        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        ItemStack item = buildMMOItem(config);
        if (item != null) {
            return item;
        }
        String name = config.getString("name", "<yellow>MMOItem</yellow>");
        return new ItemBuilder(Material.DIAMOND_SWORD)
                .name(TextUtil.parse(name))
                .build();
    }

    @Nullable
    private ItemStack buildMMOItem(@NotNull ConfigurationSection config) {
        String value = config.getString("value", "");
        String[] parts = value.split(":");
        if (parts.length < 2) {
            return null;
        }
        Type type = MMOItems.plugin.getTypes().get(parts[0].trim().toUpperCase());
        if (type == null) {
            return null;
        }
        String id = parts[1].trim().toUpperCase();
        int amount = 1;
        if (parts.length >= 3) {
            try {
                amount = Math.max(1, Integer.parseInt(parts[2].trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        ItemStack item = MMOItems.plugin.getItem(type, id);
        if (item != null) {
            item.setAmount(amount);
        }
        return item;
    }
}
