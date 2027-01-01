package net.danh.dungeon.lives;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public final class PlayerLivesData {

    private final UUID playerUuid;
    private int lives;
    private int maxLives;
    private int regenAmount;
    private int regenIntervalSeconds;
    private long lastRegenAtMillis;

    public PlayerLivesData(
            @NotNull UUID playerUuid,
            int lives,
            int maxLives,
            int regenAmount,
            int regenIntervalSeconds,
            long lastRegenAtMillis
    ) {
        this.playerUuid = playerUuid;
        this.lives = Math.max(0, lives);
        this.maxLives = Math.max(1, maxLives);
        this.regenAmount = Math.max(0, regenAmount);
        this.regenIntervalSeconds = Math.max(0, regenIntervalSeconds);
        this.lastRegenAtMillis = lastRegenAtMillis;
    }

    @NotNull
    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, Math.min(maxLives, lives));
    }

    public int getMaxLives() {
        return maxLives;
    }

    public void setMaxLives(int maxLives) {
        this.maxLives = Math.max(1, maxLives);
        if (this.lives > this.maxLives) {
            this.lives = this.maxLives;
        }
    }

    public int getRegenAmount() {
        return regenAmount;
    }

    public void setRegenAmount(int regenAmount) {
        this.regenAmount = Math.max(0, regenAmount);
    }

    public int getRegenIntervalSeconds() {
        return regenIntervalSeconds;
    }

    public void setRegenIntervalSeconds(int regenIntervalSeconds) {
        this.regenIntervalSeconds = Math.max(0, regenIntervalSeconds);
    }

    public long getLastRegenAtMillis() {
        return lastRegenAtMillis;
    }

    public void setLastRegenAtMillis(long lastRegenAtMillis) {
        this.lastRegenAtMillis = lastRegenAtMillis;
    }
}
