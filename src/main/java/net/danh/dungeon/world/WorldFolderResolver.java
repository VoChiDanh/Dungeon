package net.danh.dungeon.world;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WorldFolderResolver {

    private WorldFolderResolver() {
        // Utility class
    }

    @NotNull
    public static Path getWorldContainerPath() {
        return Bukkit.getWorldContainer().toPath();
    }

    @NotNull
    public static Path resolveWorldPath(@NotNull String worldName) {
        World loadedWorld = Bukkit.getWorld(worldName);
        if (loadedWorld != null) {
            try {
                // Paper native modern method
                return loadedWorld.getWorldPath();
            } catch (NoSuchMethodError ignored) {
                return loadedWorld.getWorldFolder().toPath();
            }
        }

        Path container = getWorldContainerPath();

        if (VersionDetector.isLegacyWorldLayout()) {
            // <= 1.21.11: Check server root first
            Path legacyPath = container.resolve(worldName);
            if (Files.exists(legacyPath)) {
                return legacyPath;
            }
            // Fallback check dimension structure
            Path dimensionPath = container.resolve("world").resolve("dimensions").resolve("minecraft").resolve(worldName);
            if (Files.exists(dimensionPath)) {
                return dimensionPath;
            }
            return legacyPath;
        } else {
            // >= 26.1: Check modern dimension structure first
            Path dimensionMinecraftPath = container.resolve("world").resolve("dimensions").resolve("minecraft").resolve(worldName);
            if (Files.exists(dimensionMinecraftPath)) {
                return dimensionMinecraftPath;
            }
            Path dimensionGenericPath = container.resolve("world").resolve("dimensions").resolve(worldName);
            if (Files.exists(dimensionGenericPath)) {
                return dimensionGenericPath;
            }
            // Fallback check root
            Path rootPath = container.resolve(worldName);
            if (Files.exists(rootPath)) {
                return rootPath;
            }
            return dimensionMinecraftPath;
        }
    }

    @NotNull
    public static Path resolveRegionPath(@NotNull String worldName) {
        Path worldPath = resolveWorldPath(worldName);
        return worldPath.resolve("region");
    }

    @NotNull
    public static CompletableFuture<Void> copyWorldFolderAsync(@NotNull Path source, @NotNull Path target) {
        return CompletableFuture.runAsync(() -> {
            try {
                if (!Files.exists(source)) {
                    throw new IllegalArgumentException("Source world folder does not exist: " + source);
                }
                if (!Files.exists(target)) {
                    Files.createDirectories(target);
                }

                Files.walkFileTree(source, new SimpleFileVisitor<>() {
                    @Override
                    @NotNull
                    public FileVisitResult preVisitDirectory(@NotNull Path dir, @NotNull BasicFileAttributes attrs) throws IOException {
                        Path relative = source.relativize(dir);
                        Path destination = target.resolve(relative);
                        if (!Files.exists(destination)) {
                            Files.createDirectories(destination);
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    @NotNull
                    public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                        String fileName = file.getFileName().toString();
                        // Skip session lock and UID file to prevent conflicts
                        if (fileName.equals("uid.dat") || fileName.equals("session.lock")) {
                            return FileVisitResult.CONTINUE;
                        }
                        Path relative = source.relativize(file);
                        Path destination = target.resolve(relative);
                        Files.copy(file, destination, StandardCopyOption.REPLACE_EXISTING);
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException e) {
                throw new RuntimeException("Failed to copy world folder from " + source + " to " + target, e);
            }
        });
    }

    @NotNull
    public static CompletableFuture<Void> deleteWorldFolderAsync(@NotNull Path target) {
        return CompletableFuture.runAsync(() -> {
            try {
                if (!Files.exists(target)) {
                    return;
                }
                Files.walkFileTree(target, new SimpleFileVisitor<>() {
                    @Override
                    @NotNull
                    public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                        Files.deleteIfExists(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    @NotNull
                    public FileVisitResult postVisitDirectory(@NotNull Path dir, @Nullable IOException exc) throws IOException {
                        Files.deleteIfExists(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete world folder: " + target, e);
            }
        });
    }
}
