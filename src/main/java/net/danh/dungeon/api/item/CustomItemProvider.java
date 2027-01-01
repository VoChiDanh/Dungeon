package net.danh.dungeon.api.item;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CustomItemProvider {

    @NotNull
    String getPrefix();

    @Nullable
    ItemStack createItem(@NotNull String rawData);
}
