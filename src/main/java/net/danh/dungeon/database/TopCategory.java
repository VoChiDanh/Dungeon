package net.danh.dungeon.database;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum TopCategory {
    FASTEST_TIME("fastest"),
    PARTY_FASTEST_TIME("partyfastest"),
    MOST_KILLS("kills"),
    MOST_CLEARS("clears");

    private final String key;

    TopCategory(@NotNull String key) {
        this.key = key;
    }

    @NotNull
    public String getKey() {
        return key;
    }

    @Nullable
    public static TopCategory fromKey(@NotNull String input) {
        for (TopCategory category : values()) {
            if (category.key.equalsIgnoreCase(input) || category.name().equalsIgnoreCase(input)) {
                return category;
            }
        }
        return null;
    }
}
