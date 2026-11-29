package net.danh.dungeon.api.mob;

import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record DungeonMobSpec(
        @NotNull String providerId, // "VANILLA", "MYTHICMOBS", etc.
        @Nullable EntityType entityType,
        @Nullable String customName,
        @Nullable String externalMobId, // For MythicMobs
        double maxHealth,
        double attackDamage,
        double movementSpeed,
        int amount,
        @Nullable ItemStack helmet,
        @Nullable ItemStack chestplate,
        @Nullable ItemStack leggings,
        @Nullable ItemStack boots,
        @Nullable ItemStack mainHand,
        @Nullable ItemStack offHand
) {
    public static DungeonMobSpec vanillaDefault(@NotNull EntityType type, int amount) {
        return new DungeonMobSpec("VANILLA", type, null, null, 20.0, 3.0, 0.23, amount, null, null, null, null, null, null);
    }
}
