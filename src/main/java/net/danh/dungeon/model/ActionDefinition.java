package net.danh.dungeon.model;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public record ActionDefinition(
        @NotNull String id,
        @NotNull String type,
        @NotNull ConfigurationSection config
) {
}
