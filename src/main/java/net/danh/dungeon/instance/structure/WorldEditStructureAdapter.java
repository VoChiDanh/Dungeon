package net.danh.dungeon.instance.structure;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import java.io.File;
import java.io.FileInputStream;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public final class WorldEditStructureAdapter implements StructureAdapter {

    private final Dungeon plugin;
    private final PaperStructureAdapter paperFallback;

    public WorldEditStructureAdapter(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.paperFallback = new PaperStructureAdapter(plugin);
    }

    @Override
    @NotNull
    public CompletableFuture<Void> saveStructure(@NotNull File targetFile, @NotNull Location min, @NotNull Location max, @NotNull Location origin) {
        return paperFallback.saveStructure(targetFile, min, max, origin);
    }

    @Override
    @NotNull
    public CompletableFuture<Void> pasteStructure(@NotNull File sourceFile, @NotNull Location targetOrigin) {
        String name = sourceFile.getName().toLowerCase();
        if (!name.endsWith(".schem") && !name.endsWith(".schematic")) {
            return paperFallback.pasteStructure(sourceFile, targetOrigin);
        }
        if (!Bukkit.getPluginManager().isPluginEnabled("WorldEdit")
                && !Bukkit.getPluginManager().isPluginEnabled("FastAsyncWorldEdit")) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("WorldEdit or FastAsyncWorldEdit is required to paste .schem files: " + sourceFile.getName()));
        }

        CompletableFuture<Void> future = new CompletableFuture<>();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            ClipboardFormat format = ClipboardFormats.findByFile(sourceFile);
            if (format == null) {
                future.completeExceptionally(new IllegalArgumentException("Unsupported schematic format: " + sourceFile.getName()));
                return;
            }
            try (ClipboardReader reader = format.getReader(new FileInputStream(sourceFile))) {
                Clipboard clipboard = reader.read();
                Bukkit.getScheduler().runTask(plugin, () -> {
                    try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(targetOrigin.getWorld()))) {
                        Operation operation = new ClipboardHolder(clipboard)
                                .createPaste(editSession)
                                .to(BlockVector3.at(targetOrigin.getBlockX(), targetOrigin.getBlockY(), targetOrigin.getBlockZ()))
                                .ignoreAirBlocks(false)
                                .build();
                        Operations.complete(operation);
                        future.complete(null);
                    } catch (Exception e) {
                        future.completeExceptionally(e);
                    }
                });
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    @Override
    @NotNull
    public CompletableFuture<Void> clearArea(@NotNull Location min, @NotNull Location max) {
        return paperFallback.clearArea(min, max);
    }
}
