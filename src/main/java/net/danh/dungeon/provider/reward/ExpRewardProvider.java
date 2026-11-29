package net.danh.dungeon.provider.reward;

import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ExpRewardProvider implements RewardProvider {

    @Override
    @NotNull
    public String getId() {
        return "EXP";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        int amount = config.getInt("amount", 100);
        player.giveExp(amount);
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        int amount = config.getInt("amount", 100);
        return new ItemBuilder(Material.EXPERIENCE_BOTTLE)
                .name("<green>Experience Reward: " + amount + " EXP</green>")
                .build();
    }
}
