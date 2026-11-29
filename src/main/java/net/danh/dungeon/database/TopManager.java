package net.danh.dungeon.database;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class TopManager {

    private final Dungeon plugin;
    private final DatabaseManager databaseManager;
    private final Map<String, CachedTop> cache = new ConcurrentHashMap<>();

    private record CachedTop(@NotNull List<TopRecord> records, long cachedAtMillis) {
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
        String key = arenaId.toLowerCase();
        long ttlMillis = plugin.getConfigManager().getLeaderboardCacheTtlSeconds() * 1000L;
        CachedTop cached = cache.get(key);
        if (cached != null && !cached.isExpired(ttlMillis)) {
            return CompletableFuture.completedFuture(cached.records());
        }

        return databaseManager.getTopRecords(arenaId, limit).thenApply(records -> {
            cache.put(key, new CachedTop(records, System.currentTimeMillis()));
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
                names.add(p.getName());
            } else {
                String offline = Bukkit.getOfflinePlayer(uuid).getName();
                names.add(offline != null ? offline : unknown);
            }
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

        cache.remove(arenaId);
        return databaseManager.saveRecord(record);
    }

    public void invalidateCache(@NotNull String arenaId) {
        cache.remove(arenaId.toLowerCase());
    }

    public void clearCache() {
        cache.clear();
    }
}
