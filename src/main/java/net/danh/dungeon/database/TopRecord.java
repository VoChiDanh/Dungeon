package net.danh.dungeon.database;

import org.jetbrains.annotations.NotNull;

public record TopRecord(
        int id,
        @NotNull String arenaId,
        int clearTimeSeconds,
        @NotNull String playerNames,
        int partySize,
        @NotNull String rank,
        long completedAtMillis
) {
}
