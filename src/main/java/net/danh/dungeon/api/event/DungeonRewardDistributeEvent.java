package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonSession;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonRewardDistributeEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final Player player;
    private boolean cancelled = false;

    public DungeonRewardDistributeEvent(@NotNull DungeonSession session, @NotNull Player player) {
        this.session = session;
        this.player = player;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public Player getPlayer() {
        return player;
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
