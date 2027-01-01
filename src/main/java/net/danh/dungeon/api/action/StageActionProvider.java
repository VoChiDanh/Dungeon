package net.danh.dungeon.api.action;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public interface StageActionProvider {

    @NotNull
    String getType();

    @NotNull
    StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config);
}
