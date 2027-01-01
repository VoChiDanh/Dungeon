package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonSession;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonStageCompleteEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final DungeonSession session;
    private final int stageNumber;

    public DungeonStageCompleteEvent(@NotNull DungeonSession session, int stageNumber) {
        this.session = session;
        this.stageNumber = stageNumber;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    public int getStageNumber() {
        return stageNumber;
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
