package net.danh.dungeon.provider.condition;

import net.danh.dungeon.api.condition.WaveConditionProvider;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonWave;
import org.jetbrains.annotations.NotNull;

public final class SurviveTimeCondition implements WaveConditionProvider {

    @Override
    @NotNull
    public String getId() {
        return "SURVIVE_TIME";
    }

    @Override
    public boolean isWaveComplete(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        // When survive countdown finishes
        return session.getWaveCountdownSeconds() <= 0;
    }

    @Override
    public void onWaveStart(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        session.setWaveCountdownSeconds(wave.getSurviveTimeSeconds());
    }
}
