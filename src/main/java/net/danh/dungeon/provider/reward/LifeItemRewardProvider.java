package net.danh.dungeon.provider.reward;

import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.reward.RewardProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class LifeItemRewardProvider implements RewardProvider {

    private final Dungeon plugin;

    public LifeItemRewardProvider(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "LIFE_ITEM";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        int amount = Math.max(1, config.getInt("amount", parseAmount(config.getString("value", "1"))));
        ItemStack item = plugin.getItemFactory().createLifeCrystal(amount);
        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        int amount = Math.max(1, config.getInt("amount", parseAmount(config.getString("value", "1"))));
        return plugin.getItemFactory().createLifeCrystal(amount);
    }

    private int parseAmount(@NotNull String raw) {
        try {
            return Math.max(1, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }
}
