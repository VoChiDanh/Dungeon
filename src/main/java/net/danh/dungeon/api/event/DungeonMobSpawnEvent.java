package net.danh.dungeon.api.event;

import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonMobSpawnEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final DungeonMobSpec spec;
    private final Location location;
    private @Nullable Entity entity;
    private boolean cancelled = false;

    public DungeonMobSpawnEvent(@NotNull DungeonSession session, @NotNull DungeonMobSpec spec, @NotNull Location location, @Nullable Entity entity) {
        this.session = session;
        this.spec = spec;
        this.location = location;
        this.entity = entity;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public DungeonMobSpec getSpec() {
        return spec;
    }

    @NotNull
    public Location getLocation() {
        return location;
    }

    @Nullable
    public Entity getEntity() {
        return entity;
    }

    public void setEntity(@Nullable Entity entity) {
        this.entity = entity;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
