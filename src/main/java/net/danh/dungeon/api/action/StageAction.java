package net.danh.dungeon.api.action;

import org.bukkit.entity.Entity;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

public interface StageAction {

    void start(@NotNull StageActionContext context);

    void tick(@NotNull StageActionContext context);

    boolean isCompleted();

    default boolean isFailed() {
        return false;
    }

    default void cleanup(@NotNull StageActionContext context) {
    }

    default void onMobDeath(@NotNull StageActionContext context, @NotNull Entity entity) {
    }

    default void onPlayerInteract(@NotNull StageActionContext context, @NotNull PlayerInteractEvent event) {
    }

    default void onPlayerInteractEntity(@NotNull StageActionContext context, @NotNull PlayerInteractEntityEvent event) {
    }

    default void onBlockBreak(@NotNull StageActionContext context, @NotNull BlockBreakEvent event) {
    }
}
