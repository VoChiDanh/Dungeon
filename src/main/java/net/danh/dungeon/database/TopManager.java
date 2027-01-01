package net.danh.dungeon.database;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TopManager {

    private final Dungeon plugin;
    private final DatabaseManager databaseManager;
    private final Map<String, CachedTop> timeCache = new ConcurrentHashMap<>();
    private final Map<String, CachedStatTop> statCache = new ConcurrentHashMap<>();

    private record CachedTop(@NotNull List<TopRecord> records, long cachedAtMillis) {
        boolean isExpired(long ttlMillis) {
            return System.currentTimeMillis() - cachedAtMillis > ttlMillis;
        }
    }

    private record CachedStatTop(@NotNull List<TopStatRecord> records, long cachedAtMillis) {
        boolean isExpired(long ttlMillis) {
            return System.currentTimeMillis() - cachedAtMillis > ttlMillis;
        }
    }

    public TopManager(@NotNull Dungeon plugin, @NotNull DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    @NotNull
    public CompletableFuture<List<TopRecord>> getTopRecords(@NotNull String arenaId, int limit) {
        return getTopTimeRecords(arenaId, false, limit);
    }

    @NotNull
    public CompletableFuture<List<TopRecord>> getTopPartyRecords(@NotNull String arenaId, int limit) {
        return getTopTimeRecords(arenaId, true, limit);
    }

    @NotNull
    private CompletableFuture<List<TopRecord>> getTopTimeRecords(@NotNull String arenaId, boolean partyOnly, int limit) {
        String key = (partyOnly ? "party:" : "all:") + arenaId.toLowerCase();
        long ttlMillis = plugin.getConfigManager().getLeaderboardCacheTtlSeconds() * 1000L;
        CachedTop cached = timeCache.get(key);
        if (cached != null && !cached.isExpired(ttlMillis)) {
            return CompletableFuture.completedFuture(cached.records());
        }

        CompletableFuture<List<TopRecord>> future = partyOnly
                ? databaseManager.getTopPartyRecords(arenaId, limit)
                : databaseManager.getTopRecords(arenaId, limit);

        return future.thenApply(records -> {
            timeCache.put(key, new CachedTop(records, System.currentTimeMillis()));
            return records;
        });
    }

    @NotNull
    public CompletableFuture<List<TopStatRecord>> getTopStatRecords(@NotNull String arenaId, @NotNull TopCategory category, int limit) {
        if (category != TopCategory.MOST_KILLS && category != TopCategory.MOST_CLEARS) {
            return CompletableFuture.completedFuture(List.of());
        }
        boolean byKills = category == TopCategory.MOST_KILLS;
        String key = category.getKey() + ":" + arenaId.toLowerCase();
        long ttlMillis = plugin.getConfigManager().getLeaderboardCacheTtlSeconds() * 1000L;
        CachedStatTop cached = statCache.get(key);
        if (cached != null && !cached.isExpired(ttlMillis)) {
            return CompletableFuture.completedFuture(cached.records());
        }

        return databaseManager.getTopStatRecords(arenaId, byKills, limit).thenApply(records -> {
            statCache.put(key, new CachedStatTop(records, System.currentTimeMillis()));
            return records;
        });
    }

    @NotNull
    public CompletableFuture<Void> recordVictory(@NotNull DungeonSession session, int clearTimeSeconds, @NotNull String rank) {
        String arenaId = session.getArena().getId().toLowerCase();
        String unknown = plugin.getLanguageManager().getRawString("general.unknown-player", null, "Unknown");
        List<String> names = new ArrayList<>();
        for (UUID uuid : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                if (p.hasPermission("dungeon.top.ignore")) {
                    continue;
                }
                names.add(p.getName());
            } else {
                String offline = Bukkit.getOfflinePlayer(uuid).getName();
                names.add(offline != null ? offline : unknown);
            }
        }
        if (names.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }

        String playerNames = String.join(", ", names);
        TopRecord record = new TopRecord(
                0,
                arenaId,
                clearTimeSeconds,
                playerNames,
                session.getPlayerUuids().size(),
                rank,
                System.currentTimeMillis()
        );

        invalidateCache(arenaId);
        return databaseManager.saveRecord(record);
    }

    @NotNull
    public CompletableFuture<Boolean> recordPlayerClear(@NotNull String arenaId, @NotNull UUID playerUuid,
                                                       @NotNull String playerName, int kills) {
        invalidateCache(arenaId);
        return databaseManager.recordPlayerVictoryStats(arenaId, playerUuid, playerName, kills);
    }

    @NotNull
    public CompletableFuture<Void> resetArenaTop(@NotNull String arenaId) {
        invalidateCache(arenaId);
        return databaseManager.resetArenaTop(arenaId);
    }

    @NotNull
    public CompletableFuture<Void> resetPlayerTop(@NotNull UUID playerUuid, @Nullable String arenaId) {
        if (arenaId != null) {
            invalidateCache(arenaId);
        } else {
            clearCache();
        }
        return databaseManager.resetPlayerTop(playerUuid, arenaId);
    }

    public void invalidateCache(@NotNull String arenaId) {
        String lower = arenaId.toLowerCase();
        timeCache.remove("all:" + lower);
        timeCache.remove("party:" + lower);
        statCache.remove(TopCategory.MOST_KILLS.getKey() + ":" + lower);
        statCache.remove(TopCategory.MOST_CLEARS.getKey() + ":" + lower);
    }

    public void clearCache() {
        timeCache.clear();
        statCache.clear();
    }
}
