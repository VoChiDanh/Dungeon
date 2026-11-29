package net.danh.dungeon.provider.condition;

import net.danh.dungeon.api.condition.WaveConditionProvider;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonWave;
import org.jetbrains.annotations.NotNull;

public final class KillAllCondition implements WaveConditionProvider {

    @Override
    @NotNull
    public String getId() {
        return "KILL_ALL";
    }

    @Override
    public boolean isWaveComplete(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        return session.getAliveMobCount() == 0;
    }
}
