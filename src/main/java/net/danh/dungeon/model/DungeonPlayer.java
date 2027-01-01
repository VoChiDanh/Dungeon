package net.danh.dungeon.model;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public final class DungeonPlayer {

    private final UUID playerUuid;
    private int currentLives;
    private int killCount;
    private boolean eliminated;

    public DungeonPlayer(@NotNull UUID playerUuid, int initialLives) {
        this.playerUuid = playerUuid;
        this.currentLives = Math.max(1, initialLives);
        this.killCount = 0;
        this.eliminated = false;
    }

    @NotNull
    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public int getCurrentLives() {
        return currentLives;
    }

    public void setCurrentLives(int currentLives) {
        this.currentLives = Math.max(0, currentLives);
        this.eliminated = this.currentLives <= 0;
    }

    public void decrementLife() {
        this.currentLives--;
        if (this.currentLives <= 0) {
            this.eliminated = true;
        }
    }

    public void incrementKill() {
        this.killCount++;
    }

    public int getKillCount() {
        return killCount;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }
}
