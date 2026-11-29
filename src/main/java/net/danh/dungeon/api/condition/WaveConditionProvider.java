package net.danh.dungeon.api.condition;

import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonWave;
import org.jetbrains.annotations.NotNull;

public interface WaveConditionProvider {

    @NotNull
    String getId();

    boolean isWaveComplete(@NotNull DungeonSession session, @NotNull DungeonWave wave);

    default void onWaveStart(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
    }

    default void onWaveEnd(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
    }
}
