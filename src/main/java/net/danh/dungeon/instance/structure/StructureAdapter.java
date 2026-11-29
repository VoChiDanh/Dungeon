package net.danh.dungeon.instance.structure;

import java.io.File;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public interface StructureAdapter {

    @NotNull
    CompletableFuture<Void> saveStructure(@NotNull File targetFile, @NotNull Location min, @NotNull Location max, @NotNull Location origin);

    @NotNull
    CompletableFuture<Void> pasteStructure(@NotNull File sourceFile, @NotNull Location targetOrigin);

    @NotNull
    CompletableFuture<Void> clearArea(@NotNull Location min, @NotNull Location max);
}
