package net.danh.dungeon.instance.structure;

import java.io.File;
import java.io.IOException;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;
import org.bukkit.util.BlockVector;
import org.jetbrains.annotations.NotNull;

public final class PaperStructureAdapter implements StructureAdapter {

    private final Dungeon plugin;

    public PaperStructureAdapter(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public CompletableFuture<Void> saveStructure(@NotNull File targetFile, @NotNull Location min, @NotNull Location max, @NotNull Location origin) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                StructureManager sm = Bukkit.getStructureManager();
                Structure structure = sm.createStructure();

                int minX = Math.min(min.getBlockX(), max.getBlockX());
                int minY = Math.min(min.getBlockY(), max.getBlockY());
                int minZ = Math.min(min.getBlockZ(), max.getBlockZ());

                int maxX = Math.max(min.getBlockX(), max.getBlockX());
                int maxY = Math.max(min.getBlockY(), max.getBlockY());
                int maxZ = Math.max(min.getBlockZ(), max.getBlockZ());

                BlockVector size = new BlockVector(maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1);
                Location startLoc = new Location(min.getWorld(), minX, minY, minZ);

                structure.fill(startLoc, size, false);

                if (!targetFile.getParentFile().exists()) {
                    targetFile.getParentFile().mkdirs();
                }
                sm.saveStructure(targetFile, structure);
                future.complete(null);
            } catch (IOException e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

    @Override
    @NotNull
    public CompletableFuture<Void> pasteStructure(@NotNull File sourceFile, @NotNull Location targetOrigin) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                if (!sourceFile.exists()) {
                    future.completeExceptionally(new IllegalArgumentException("Structure file does not exist: " + sourceFile));
                    return;
                }
                StructureManager sm = Bukkit.getStructureManager();
                Structure structure = sm.loadStructure(sourceFile);
                structure.place(targetOrigin, false, StructureRotation.NONE, Mirror.NONE, -1, 1.0f, new Random());
                future.complete(null);
            } catch (IOException e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

    @Override
    @NotNull
    public CompletableFuture<Void> clearArea(@NotNull Location min, @NotNull Location max) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            World world = min.getWorld();
            if (world == null) {
                future.complete(null);
                return;
            }

            int minX = Math.min(min.getBlockX(), max.getBlockX());
            int minY = Math.max(world.getMinHeight(), Math.min(min.getBlockY(), max.getBlockY()));
            int minZ = Math.min(min.getBlockZ(), max.getBlockZ());

            int maxX = Math.max(min.getBlockX(), max.getBlockX());
            int maxY = Math.min(world.getMaxHeight() - 1, Math.max(min.getBlockY(), max.getBlockY()));
            int maxZ = Math.max(min.getBlockZ(), max.getBlockZ());

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
            future.complete(null);
        });

        return future;
    }
}
