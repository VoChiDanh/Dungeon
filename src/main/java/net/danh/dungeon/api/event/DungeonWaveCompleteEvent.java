package net.danh.dungeon.api.event;

import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonWave;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public final class DungeonWaveCompleteEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();
    private final DungeonSession session;
    private final DungeonWave wave;

    public DungeonWaveCompleteEvent(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        this.session = session;
        this.wave = wave;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public DungeonWave getWave() {
        return wave;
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
