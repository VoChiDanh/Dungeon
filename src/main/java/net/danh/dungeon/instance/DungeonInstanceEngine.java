package net.danh.dungeon.instance;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.MobSpawnerPoint;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public interface DungeonInstanceEngine {

    @NotNull
    CompletableFuture<Location> setupSession(@NotNull DungeonSession session);

    @NotNull
    CompletableFuture<Void> cleanupSession(@NotNull DungeonSession session);

    @NotNull
    Location getStartLocation(@NotNull DungeonSession session);

    @NotNull
    Location getLobbyLocation(@NotNull DungeonSession session);

    @NotNull
    List<Location> resolveSpawners(@NotNull DungeonSession session, @NotNull List<MobSpawnerPoint> spawners);

    @NotNull
    List<Location> resolveGates(@NotNull DungeonSession session, @NotNull DungeonGate gate);
}
