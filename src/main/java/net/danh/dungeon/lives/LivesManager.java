package net.danh.dungeon.lives;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.config.ConfigManager;
import net.danh.dungeon.database.DatabaseManager;
import org.jetbrains.annotations.NotNull;

public final class LivesManager {

    private final Dungeon plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, PlayerLivesData> cache = new ConcurrentHashMap<>();

    public LivesManager(@NotNull Dungeon plugin, @NotNull DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    @NotNull
    public CompletableFuture<PlayerLivesData> loadPlayer(@NotNull UUID playerUuid) {
        ConfigManager cfg = plugin.getConfigManager();
        return databaseManager.loadPlayerLives(
                playerUuid,
                cfg.getLivesDefaultStart(),
                cfg.getLivesDefaultMax(),
                cfg.getLivesRegenAmount(),
                cfg.getLivesRegenIntervalSeconds()
        ).thenApply(data -> {
            applyRegen(data);
            cache.put(playerUuid, data);
            return data;
        });
    }

    public void unloadPlayer(@NotNull UUID playerUuid) {
        PlayerLivesData data = cache.remove(playerUuid);
        if (data != null) {
            databaseManager.savePlayerLives(data);
        }
    }

    public void saveAll() {
        for (PlayerLivesData data : cache.values()) {
            databaseManager.savePlayerLives(data);
        }
    }

    @NotNull
    public PlayerLivesData getOrCreateCached(@NotNull UUID playerUuid) {
        PlayerLivesData data = cache.computeIfAbsent(playerUuid, uuid -> {
            ConfigManager cfg = plugin.getConfigManager();
            return new PlayerLivesData(
                    uuid,
                    cfg.getLivesDefaultStart(),
                    cfg.getLivesDefaultMax(),
                    cfg.getLivesRegenAmount(),
                    cfg.getLivesRegenIntervalSeconds(),
                    System.currentTimeMillis()
            );
        });
        applyRegen(data);
        return data;
    }

    public void applyRegen(@NotNull PlayerLivesData data) {
        if (data.getLives() >= data.getMaxLives()) {
            data.setLastRegenAtMillis(System.currentTimeMillis());
            return;
        }
        int intervalSec = data.getRegenIntervalSeconds();
        int amount = data.getRegenAmount();
        if (intervalSec <= 0 || amount <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long intervalMs = intervalSec * 1000L;
        long elapsed = now - data.getLastRegenAtMillis();
        if (elapsed >= intervalMs) {
            long cycles = elapsed / intervalMs;
            int gained = (int) Math.min(Integer.MAX_VALUE, cycles * amount);
            data.setLives(data.getLives() + gained);
            if (data.getLives() >= data.getMaxLives()) {
                data.setLastRegenAtMillis(now);
            } else {
                data.setLastRegenAtMillis(data.getLastRegenAtMillis() + (cycles * intervalMs));
            }
            databaseManager.savePlayerLives(data);
        }
    }

    public int getLives(@NotNull UUID playerUuid) {
        return getOrCreateCached(playerUuid).getLives();
    }

    public int getMaxLives(@NotNull UUID playerUuid) {
        return getOrCreateCached(playerUuid).getMaxLives();
    }

    public void addLives(@NotNull UUID playerUuid, int amount) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setLives(data.getLives() + Math.max(0, amount));
        databaseManager.savePlayerLives(data);
    }

    public void reduceLives(@NotNull UUID playerUuid, int amount) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setLives(data.getLives() - Math.max(0, amount));
        databaseManager.savePlayerLives(data);
    }

    public void setLives(@NotNull UUID playerUuid, int lives) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setLives(lives);
        databaseManager.savePlayerLives(data);
    }

    public void addMaxLives(@NotNull UUID playerUuid, int amount) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setMaxLives(data.getMaxLives() + amount);
        databaseManager.savePlayerLives(data);
    }

    public void setRegenAmount(@NotNull UUID playerUuid, int amount) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setRegenAmount(amount);
        databaseManager.savePlayerLives(data);
    }

    public void setRegenInterval(@NotNull UUID playerUuid, int intervalSeconds) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setRegenIntervalSeconds(intervalSeconds);
        databaseManager.savePlayerLives(data);
    }

    public void resetRegen(@NotNull UUID playerUuid) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        data.setRegenAmount(plugin.getConfigManager().getLivesRegenAmount());
        data.setRegenIntervalSeconds(plugin.getConfigManager().getLivesRegenIntervalSeconds());
        databaseManager.savePlayerLives(data);
    }

    public long getTimeToNextRegenSeconds(@NotNull UUID playerUuid) {
        PlayerLivesData data = getOrCreateCached(playerUuid);
        if (data.getLives() >= data.getMaxLives() || data.getRegenIntervalSeconds() <= 0 || data.getRegenAmount() <= 0) {
            return 0L;
        }
        long nextAt = data.getLastRegenAtMillis() + (data.getRegenIntervalSeconds() * 1000L);
        return Math.max(0L, (nextAt - System.currentTimeMillis()) / 1000L);
    }
}
