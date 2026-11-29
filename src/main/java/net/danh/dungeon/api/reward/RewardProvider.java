package net.danh.dungeon.api.reward;

import net.danh.dungeon.Dungeon;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public interface RewardProvider {

    @NotNull
    String getId();

    void giveReward(@NotNull Player player, @NotNull ConfigurationSection config);

    @NotNull
    ItemStack getDisplayIcon(@NotNull ConfigurationSection config);

    default void onRegister(@NotNull Dungeon plugin) {
    }
}
