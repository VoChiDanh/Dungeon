package net.danh.dungeon.database;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public record TopStatRecord(
        @NotNull UUID playerUuid,
        @NotNull String playerName,
        int value
) {
}
