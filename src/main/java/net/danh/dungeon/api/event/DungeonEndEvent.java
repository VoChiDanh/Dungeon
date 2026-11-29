package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonState;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final DungeonState endState; // VICTORY or DEFEAT

    public DungeonEndEvent(@NotNull DungeonSession session, @NotNull DungeonState endState) {
        this.session = session;
        this.endState = endState;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public DungeonState getEndState() {
        return endState;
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
