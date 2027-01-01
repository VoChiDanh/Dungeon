package net.danh.dungeon.world;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.hook.multiverse.MultiverseInventoriesHook;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WorldInstanceManager {

    private final Dungeon plugin;

    public WorldInstanceManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void cleanupLeftoverSessionWorlds() {
        File container = WorldFolderResolver.getWorldContainerPath().toFile();
        File[] dirs = container.listFiles(File::isDirectory);
        if (dirs == null) {
            return;
        }
        for (File dir : dirs) {
            String name = dir.getName();
            if (name.startsWith("dungeon_inst_")) {
                MultiverseInventoriesHook.removeWorldFromGroups(plugin, name);
                WorldFolderResolver.deleteWorldFolderAsync(dir.toPath());
            }
        }
    }

    @NotNull
    public World getOrCreateSharedVoidWorld(@NotNull String worldName) {
        World existing = Bukkit.getWorld(worldName);
        if (existing != null) {
            return existing;
        }

        WorldCreator creator = new WorldCreator(worldName);
        creator.type(WorldType.FLAT);
        creator.generateStructures(false);
        creator.generator(new VoidChunkGenerator());

        World created = creator.createWorld();
        if (created == null) {
            throw new IllegalStateException("Failed to create shared void world: " + worldName);
        }
        return created;
    }

    @NotNull
    public CompletableFuture<World> cloneAndLoadSessionWorldAsync(@NotNull String templateWorldName, @NotNull String sessionWorldName) {
        Path sourcePath = WorldFolderResolver.resolveWorldPath(templateWorldName);
        Path targetPath = WorldFolderResolver.getWorldContainerPath().resolve(sessionWorldName);

        return WorldFolderResolver.copyWorldFolderAsync(sourcePath, targetPath).thenApplyAsync(v -> {
            CompletableFuture<World> loadFuture = new CompletableFuture<>();
            Bukkit.getScheduler().runTask(plugin, () -> {
                try {
                    WorldCreator creator = new WorldCreator(sessionWorldName);
                    World loaded = creator.createWorld();
                    if (loaded == null) {
                        loadFuture.completeExceptionally(new IllegalStateException("Could not load cloned session world: " + sessionWorldName));
                    } else {
                        loaded.setAutoSave(false);
                        loadFuture.complete(loaded);
                    }
                } catch (Exception e) {
                    loadFuture.completeExceptionally(e);
                }
            });
            return loadFuture.join();
        });
    }

    @NotNull
    public CompletableFuture<Void> unloadAndDeleteSessionWorldAsync(@NotNull World sessionWorld) {
        String worldName = sessionWorld.getName();
        Path worldPath = WorldFolderResolver.resolveWorldPath(worldName);

        CompletableFuture<Void> future = new CompletableFuture<>();
        Bukkit.getScheduler().runTask(plugin, () -> {
            boolean unloaded = Bukkit.unloadWorld(sessionWorld, false);
            if (!unloaded) {
                plugin.getComponentLogger().warn(net.kyori.adventure.text.Component.text("Could not unload world: " + worldName + ", will force retry."));
            }
            WorldFolderResolver.deleteWorldFolderAsync(worldPath)
                    .thenRun(() -> future.complete(null))
                    .exceptionally(ex -> {
                        future.completeExceptionally(ex);
                        return null;
                    });
        });
        return future;
    }

    public static final class VoidChunkGenerator extends ChunkGenerator {
        @Override
        public boolean shouldGenerateNoise() {
            return false;
        }

        @Override
        public boolean shouldGenerateSurface() {
            return false;
        }

        @Override
        public boolean shouldGenerateBedrock() {
            return false;
        }

        @Override
        public boolean shouldGenerateCaves() {
            return false;
        }

        @Override
        public boolean shouldGenerateDecorations() {
            return false;
        }

        @Override
        public boolean shouldGenerateMobs() {
            return false;
        }

        @Override
        public boolean shouldGenerateStructures() {
            return false;
        }
    }
}
