package net.danh.dungeon.api.requirement;

import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public interface RequirementProvider {

    @NotNull
    String getId();

    boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config);

    void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config);

    @NotNull
    Component getFailureMessage(@NotNull ConfigurationSection config);

    @NotNull
    ItemStack getDisplayIcon(@NotNull ConfigurationSection config);

    default void onRegister(@NotNull Dungeon plugin) {
    }
}
