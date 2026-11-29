package net.danh.dungeon.instance;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.MobSpawnerPoint;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class WorldInstanceEngine implements DungeonInstanceEngine {

    private final Dungeon plugin;

    public WorldInstanceEngine(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public CompletableFuture<Location> setupSession(@NotNull DungeonSession session) {
        DungeonArena arena = session.getArena();
        Location start = arena.getStartLocation();
        if (start == null || start.getWorld() == null) {
            World defaultWorld = Bukkit.getWorlds().get(0);
            start = new Location(defaultWorld, 0.5, 64.0, 0.5);
        }
        session.setOriginLocation(start);
        return CompletableFuture.completedFuture(start);
    }

    @Override
    @NotNull
    public CompletableFuture<Void> cleanupSession(@NotNull DungeonSession session) {
        // Reset gates
        for (DungeonGate gate : session.getArena().getGates()) {
            gate.close(session.getOriginLocation());
        }
        return CompletableFuture.completedFuture(null);
    }

    @Override
    @NotNull
    public Location getStartLocation(@NotNull DungeonSession session) {
        Location start = session.getArena().getStartLocation();
        return start != null ? start : session.getOriginLocation();
    }

    @Override
    @NotNull
    public Location getLobbyLocation(@NotNull DungeonSession session) {
        Location lobby = session.getArena().getLobbyLocation();
        if (lobby != null) return lobby;
        return getStartLocation(session);
    }

    @Override
    @NotNull
    public List<Location> resolveSpawners(@NotNull DungeonSession session, @NotNull List<MobSpawnerPoint> spawners) {
        List<Location> locations = new ArrayList<>();
        Location origin = session.getOriginLocation();
        for (MobSpawnerPoint sp : spawners) {
            Location loc = sp.resolve(origin);
            if (loc != null) {
                locations.add(loc);
            }
        }
        return locations;
    }

    @Override
    @NotNull
    public List<Location> resolveGates(@NotNull DungeonSession session, @NotNull DungeonGate gate) {
        return gate.resolveLocations(session.getOriginLocation());
    }
}
