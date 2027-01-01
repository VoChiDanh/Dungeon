package net.danh.dungeon.provider.reward;

import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.reward.RewardProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class CooldownItemRewardProvider implements RewardProvider {

    private final Dungeon plugin;
    private final boolean reduceMode;

    public CooldownItemRewardProvider(@NotNull Dungeon plugin, boolean reduceMode) {
        this.plugin = plugin;
        this.reduceMode = reduceMode;
    }

    @Override
    @NotNull
    public String getId() {
        return reduceMode ? "COOLDOWN_REDUCE" : "COOLDOWN_RESET";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        ItemStack item = buildItem(config);
        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        return buildItem(config);
    }

    @NotNull
    private ItemStack buildItem(@NotNull ConfigurationSection config) {
        String value = config.getString("value", reduceMode ? "300:1" : "1");
        if (!reduceMode) {
            int amount = parseInt(value, 1);
            return plugin.getItemFactory().createCooldownResetTicket(amount);
        }
        String[] parts = value.split(":", 2);
        int seconds = parseInt(parts[0], 300);
        int amount = parts.length >= 2 ? parseInt(parts[1], 1) : 1;
        return plugin.getItemFactory().createCooldownReduceTicket(seconds, amount);
    }

    private int parseInt(@NotNull String raw, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
