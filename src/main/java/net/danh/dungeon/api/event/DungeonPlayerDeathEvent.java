package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonPlayer;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonPlayerDeathEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final Player player;
    private final DungeonPlayer dungeonPlayer;
    private boolean cancelled = false;

    public DungeonPlayerDeathEvent(@NotNull DungeonSession session, @NotNull Player player, @NotNull DungeonPlayer dungeonPlayer) {
        this.session = session;
        this.player = player;
        this.dungeonPlayer = dungeonPlayer;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public Player getPlayer() {
        return player;
    }

    @NotNull
    public DungeonPlayer getDungeonPlayer() {
        return dungeonPlayer;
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
