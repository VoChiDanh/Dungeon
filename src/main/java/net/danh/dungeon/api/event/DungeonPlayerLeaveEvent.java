package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonSession;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonPlayerLeaveEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final Player player;

    public DungeonPlayerLeaveEvent(@NotNull DungeonSession session, @NotNull Player player) {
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
    @NotNull
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
