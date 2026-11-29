package net.danh.dungeon.instance;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.instance.grid.GridCell;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.MobSpawnerPoint;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class SchematicInstanceEngine implements DungeonInstanceEngine {

    private final Dungeon plugin;

    public SchematicInstanceEngine(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public CompletableFuture<Location> setupSession(@NotNull DungeonSession session) {
        String sharedWorldName = plugin.getConfigManager().getSharedWorldName();
        World sharedWorld = plugin.getWorldInstanceManager().getOrCreateSharedVoidWorld(sharedWorldName);

        GridCell cell = plugin.getGridSpaceManager().acquireCell(sharedWorld);
        session.setInstanceContext(cell);
        Location center = cell.getCenterLocation();
        session.setOriginLocation(center);

        File schemFolder = new File(plugin.getDataFolder(), "schematics");
        File schemFile = new File(schemFolder, session.getArena().getSchematicFile());

        if (!schemFile.exists()) {
            return CompletableFuture.failedFuture(new IllegalStateException("Schematic file does not exist: " + schemFile.getName()));
        }

        return plugin.getStructureAdapter().pasteStructure(schemFile, center).thenApply(v -> {
            for (DungeonGate gate : session.getArena().getGates()) {
                gate.close(center);
            }
            return center;
        });
    }

    @Override
    @NotNull
    public CompletableFuture<Void> cleanupSession(@NotNull DungeonSession session) {
        Object ctx = session.getInstanceContext();
        if (!(ctx instanceof GridCell cell)) {
            return CompletableFuture.completedFuture(null);
        }

        Location min = cell.getMinLocation(100, 100);
        Location max = cell.getMaxLocation(100, 50, 100);

        return plugin.getStructureAdapter().clearArea(min, max).thenRun(() -> {
            plugin.getGridSpaceManager().releaseCell(cell);
        });
    }

    @Override
    @NotNull
    public Location getStartLocation(@NotNull DungeonSession session) {
        Location origin = session.getOriginLocation();
        if (origin == null) {
            origin = new Location(session.getSessionWorld(), 0, 64, 0);
        }
        DungeonArena arena = session.getArena();
        if (arena.getRelativeStart() != null) {
            return arena.getRelativeStart().toLocation(origin);
        }
        return origin;
    }

    @Override
    @NotNull
    public Location getLobbyLocation(@NotNull DungeonSession session) {
        Location origin = session.getOriginLocation();
        if (origin == null) {
            origin = new Location(session.getSessionWorld(), 0, 64, 0);
        }
        DungeonArena arena = session.getArena();
        if (arena.getRelativeLobby() != null) {
            return arena.getRelativeLobby().toLocation(origin);
        }
        return origin;
    }

    @Override
    @NotNull
    public List<Location> resolveSpawners(@NotNull DungeonSession session, @NotNull List<MobSpawnerPoint> spawners) {
        List<Location> list = new ArrayList<>();
        Location origin = session.getOriginLocation();
        for (MobSpawnerPoint sp : spawners) {
            Location loc = sp.resolve(origin);
            if (loc != null) {
                list.add(loc);
            }
        }
        return list;
    }

    @Override
    @NotNull
    public List<Location> resolveGates(@NotNull DungeonSession session, @NotNull DungeonGate gate) {
        return gate.resolveLocations(session.getOriginLocation());
    }
}
