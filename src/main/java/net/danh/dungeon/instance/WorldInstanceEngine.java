package net.danh.dungeon.instance;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.hook.multiverse.MultiverseInventoriesHook;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.MobSpawnerPoint;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WorldInstanceEngine implements DungeonInstanceEngine {

    private final Dungeon plugin;

    public WorldInstanceEngine(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public CompletableFuture<Location> setupSession(@NotNull DungeonSession session) {
        DungeonArena arena = session.getArena();
        String template = arena.getWorldTemplate();

        if (!template.isEmpty()) {
            String instanceWorldName = "dungeon_inst_" + session.getSessionId().toString().substring(0, 8);
            return plugin.getWorldInstanceManager().cloneAndLoadSessionWorldAsync(template, instanceWorldName)
                    .thenApply(clonedWorld -> {
                        session.setSessionWorld(clonedWorld);
                        MultiverseInventoriesHook.addWorldToGroupsOf(plugin, template, clonedWorld.getName());
                        Location origin = resolveTemplateLocation(arena.getStartLocation(), clonedWorld);
                        session.setOriginLocation(origin);
                        for (DungeonGate gate : arena.getGates()) {
                            gate.close(origin);
                        }
                        return origin;
                    });
        }

        Location start = arena.getStartLocation();
        if (start == null || start.getWorld() == null) {
            World defaultWorld = Bukkit.getWorlds().get(0);
            start = new Location(defaultWorld, 0.5, 64.0, 0.5);
        }
        session.setSessionWorld(start.getWorld());
        session.setOriginLocation(start);
        return CompletableFuture.completedFuture(start);
    }

    @Override
    @NotNull
    public CompletableFuture<Void> cleanupSession(@NotNull DungeonSession session) {
        DungeonArena arena = session.getArena();
        World sessionWorld = session.getSessionWorld();
        if (!arena.getWorldTemplate().isEmpty() && sessionWorld != null) {
            MultiverseInventoriesHook.removeWorldFromGroups(plugin, sessionWorld.getName());
            return plugin.getWorldInstanceManager().unloadAndDeleteSessionWorldAsync(sessionWorld);
        }

        for (DungeonGate gate : arena.getGates()) {
            gate.close(session.getOriginLocation());
        }
        return CompletableFuture.completedFuture(null);
    }

    @Override
    @NotNull
    public Location getStartLocation(@NotNull DungeonSession session) {
        DungeonArena arena = session.getArena();
        World sessionWorld = session.getSessionWorld();
        if (!arena.getWorldTemplate().isEmpty() && sessionWorld != null) {
            if (arena.getRelativeStart() != null) {
                return arena.getRelativeStart().toLocation(sessionWorld.getSpawnLocation());
            }
            return resolveTemplateLocation(arena.getStartLocation(), sessionWorld);
        }
        Location start = arena.getStartLocation();
        return start != null ? start : session.getOriginLocation();
    }

    @Override
    @NotNull
    public Location getLobbyLocation(@NotNull DungeonSession session) {
        DungeonArena arena = session.getArena();
        World sessionWorld = session.getSessionWorld();
        if (!arena.getWorldTemplate().isEmpty() && sessionWorld != null) {
            if (arena.getRelativeLobby() != null) {
                return arena.getRelativeLobby().toLocation(sessionWorld.getSpawnLocation());
            }
            Location lobby = arena.getLobbyLocation();
            return lobby != null ? resolveTemplateLocation(lobby, sessionWorld) : getStartLocation(session);
        }
        Location lobby = arena.getLobbyLocation();
        if (lobby != null) {
            return lobby;
        }
        Location start = arena.getStartLocation();
        if (start != null) {
            return start;
        }
        return new Location(Bukkit.getWorlds().get(0), 0.5, 64.0, 0.5);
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

    @NotNull
    private Location resolveTemplateLocation(@Nullable Location templateLoc, @NotNull World clonedWorld) {
        if (templateLoc == null) {
            return clonedWorld.getSpawnLocation();
        }
        return new Location(clonedWorld, templateLoc.getX(), templateLoc.getY(), templateLoc.getZ(),
                templateLoc.getYaw(), templateLoc.getPitch());
    }
}
