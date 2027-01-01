package net.danh.dungeon.api.mob;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface MobProvider {

    @NotNull
    String getId();

    @NotNull
    CompletableFuture<Optional<Entity>> spawnMob(@NotNull Location location, @NotNull DungeonMobSpec spec);

    @NotNull
    default CompletableFuture<Optional<Entity>> spawnMob(@NotNull Location location, @NotNull DungeonMobSpec spec, double level) {
        return spawnMob(location, spec);
    }

    boolean isProviderMob(@NotNull Entity entity);

    @Nullable
    String getMobIdentifier(@NotNull Entity entity);

    default void onRegister(@NotNull Dungeon plugin) {
    }
}
