package net.danh.dungeon.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.lives.PlayerLivesData;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DatabaseManager {

    private final Dungeon plugin;
    private final File databaseFile;
    private final boolean mysql;
    private HikariDataSource dataSource;
    private final ExecutorService asyncExecutor = Executors.newFixedThreadPool(2);

    public DatabaseManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.mysql = "mysql".equalsIgnoreCase(plugin.getConfigManager().getDatabaseType());
        File dataDir = new File(plugin.getDataFolder(), "data");
        if (!mysql && !dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.databaseFile = new File(dataDir, plugin.getConfigManager().getDatabaseFile());
    }

    public DatabaseManager(@NotNull Dungeon plugin, @NotNull File customDbFile) {
        this.plugin = plugin;
        this.mysql = false;
        this.databaseFile = customDbFile;
    }

    public void init() {
        HikariConfig config = new HikariConfig();
        config.setPoolName("Dungeon-HikariPool");
        if (mysql) {
            String host = plugin.getConfigManager().getDatabaseHost();
            int port = plugin.getConfigManager().getDatabasePort();
            String db = plugin.getConfigManager().getDatabaseName();
            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + db + "?useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true");
            config.setUsername(plugin.getConfigManager().getDatabaseUsername());
            config.setPassword(plugin.getConfigManager().getDatabasePassword());
        } else {
            config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        }
        config.setConnectionTestQuery("SELECT 1");
        config.setMaximumPoolSize(plugin.getConfigManager().getDbMaxPoolSize());
        config.setMinimumIdle(plugin.getConfigManager().getDbMinIdle());
        config.setIdleTimeout(plugin.getConfigManager().getDbIdleTimeoutMs());
        config.setMaxLifetime(plugin.getConfigManager().getDbMaxLifetimeMs());
        config.setConnectionTimeout(plugin.getConfigManager().getDbConnectionTimeoutMs());

        this.dataSource = new HikariDataSource(config);

        CompletableFuture.runAsync(this::createTables, asyncExecutor).exceptionally(ex -> {
            plugin.getComponentLogger().error(Component.text("Failed to initialize database tables: " + ex.getMessage()));
            return null;
        });
    }

    public void initSyncForTest() {
        HikariConfig config = new HikariConfig();
        config.setPoolName("Dungeon-Test-HikariPool");
        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        config.setConnectionTestQuery("SELECT 1");
        config.setMaximumPoolSize(2);
        this.dataSource = new HikariDataSource(config);
        createTables();
    }

    private void createTables() {
        String idCol = mysql
                ? "id INT AUTO_INCREMENT PRIMARY KEY"
                : "id INTEGER PRIMARY KEY AUTOINCREMENT";

        String createTopTableSql = "CREATE TABLE IF NOT EXISTS dungeon_top_records ("
                + idCol + ", "
                + "arena_id VARCHAR(128) NOT NULL, "
                + "clear_time_seconds INT NOT NULL, "
                + "player_names TEXT NOT NULL, "
                + "party_size INT NOT NULL, "
                + "`rank` VARCHAR(128) NOT NULL, "
                + "completed_at BIGINT NOT NULL"
                + ");";

        String createTopIndexSql = """
                CREATE INDEX IF NOT EXISTS idx_arena_time
                ON dungeon_top_records (arena_id, clear_time_seconds);
                """;

        String createStatsTableSql = """
                CREATE TABLE IF NOT EXISTS dungeon_player_stats (
                    arena_id VARCHAR(128) NOT NULL,
                    player_uuid VARCHAR(36) NOT NULL,
                    player_name VARCHAR(64) NOT NULL,
                    kills INT NOT NULL DEFAULT 0,
                    clears INT NOT NULL DEFAULT 0,
                    first_cleared_at BIGINT NOT NULL DEFAULT 0,
                    PRIMARY KEY (arena_id, player_uuid)
                );
                """;

        String createLivesTableSql = """
                CREATE TABLE IF NOT EXISTS dungeon_player_lives (
                    player_uuid VARCHAR(36) PRIMARY KEY,
                    lives INT NOT NULL,
                    max_lives INT NOT NULL,
                    regen_amount INT NOT NULL,
                    regen_interval_seconds INT NOT NULL,
                    last_regen_at BIGINT NOT NULL
                );
                """;

        String createCooldownsTableSql = """
                CREATE TABLE IF NOT EXISTS dungeon_cooldowns (
                    player_uuid VARCHAR(36) NOT NULL,
                    arena_id VARCHAR(128) NOT NULL,
                    expires_at BIGINT NOT NULL,
                    PRIMARY KEY (player_uuid, arena_id)
                );
                """;

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTopTableSql);
            if (!mysql) {
                stmt.execute(createTopIndexSql);
            }
            stmt.execute(createStatsTableSql);
            stmt.execute(createLivesTableSql);
            stmt.execute(createCooldownsTableSql);
        } catch (SQLException e) {
            plugin.getComponentLogger().error(Component.text("Error creating database schema: " + e.getMessage()));
        }
    }

    @NotNull
    public CompletableFuture<Void> saveRecord(@NotNull TopRecord record) {
        return CompletableFuture.runAsync(() -> {
            String sql = """
                    INSERT INTO dungeon_top_records (arena_id, clear_time_seconds, player_names, party_size, `rank`, completed_at)
                    VALUES (?, ?, ?, ?, ?, ?);
                    """;
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, record.arenaId().toLowerCase());
                stmt.setInt(2, record.clearTimeSeconds());
                stmt.setString(3, record.playerNames());
                stmt.setInt(4, record.partySize());
                stmt.setString(5, record.rank());
                stmt.setLong(6, record.completedAtMillis());
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error saving dungeon top record: " + e.getMessage()));
            }
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<List<TopRecord>> getTopRecords(@NotNull String arenaId, int limit) {
        return queryTopTimeRecords(arenaId, false, limit);
    }

    @NotNull
    public CompletableFuture<List<TopRecord>> getTopPartyRecords(@NotNull String arenaId, int limit) {
        return queryTopTimeRecords(arenaId, true, limit);
    }

    @NotNull
    private CompletableFuture<List<TopRecord>> queryTopTimeRecords(@NotNull String arenaId, boolean partyOnly, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            List<TopRecord> results = new ArrayList<>();
            String sql = partyOnly
                    ? """
                    SELECT id, arena_id, clear_time_seconds, player_names, party_size, `rank`, completed_at
                    FROM dungeon_top_records
                    WHERE arena_id = ? AND party_size > 1
                    ORDER BY clear_time_seconds ASC
                    LIMIT ?;
                    """
                    : """
                    SELECT id, arena_id, clear_time_seconds, player_names, party_size, `rank`, completed_at
                    FROM dungeon_top_records
                    WHERE arena_id = ?
                    ORDER BY clear_time_seconds ASC
                    LIMIT ?;
                    """;
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, arenaId.toLowerCase());
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(new TopRecord(
                                rs.getInt("id"),
                                rs.getString("arena_id"),
                                rs.getInt("clear_time_seconds"),
                                rs.getString("player_names"),
                                rs.getInt("party_size"),
                                rs.getString("rank"),
                                rs.getLong("completed_at")
                        ));
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error fetching dungeon top records: " + e.getMessage()));
            }
            return results;
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Boolean> recordPlayerVictoryStats(@NotNull String arenaId, @NotNull UUID playerUuid,
                                                              @NotNull String playerName, int killsToAdd) {
        return CompletableFuture.supplyAsync(() -> {
            String lowerArena = arenaId.toLowerCase();
            String uuidStr = playerUuid.toString();
            long now = System.currentTimeMillis();

            String selectSql = "SELECT clears, first_cleared_at FROM dungeon_player_stats WHERE arena_id = ? AND player_uuid = ?;";
            try (Connection conn = dataSource.getConnection()) {
                boolean exists = false;
                boolean isFirstClear = true;
                try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                    selectStmt.setString(1, lowerArena);
                    selectStmt.setString(2, uuidStr);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (rs.next()) {
                            exists = true;
                            isFirstClear = rs.getLong("first_cleared_at") <= 0L && rs.getInt("clears") <= 0;
                        }
                    }
                }

                if (!exists) {
                    String insertSql = """
                            INSERT INTO dungeon_player_stats (arena_id, player_uuid, player_name, kills, clears, first_cleared_at)
                            VALUES (?, ?, ?, ?, 1, ?);
                            """;
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, lowerArena);
                        insertStmt.setString(2, uuidStr);
                        insertStmt.setString(3, playerName);
                        insertStmt.setInt(4, Math.max(0, killsToAdd));
                        insertStmt.setLong(5, now);
                        insertStmt.executeUpdate();
                    }
                    return true;
                } else {
                    String updateSql = """
                            UPDATE dungeon_player_stats
                            SET player_name = ?, kills = kills + ?, clears = clears + 1,
                                first_cleared_at = CASE WHEN first_cleared_at <= 0 THEN ? ELSE first_cleared_at END
                            WHERE arena_id = ? AND player_uuid = ?;
                            """;
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, playerName);
                        updateStmt.setInt(2, Math.max(0, killsToAdd));
                        updateStmt.setLong(3, now);
                        updateStmt.setString(4, lowerArena);
                        updateStmt.setString(5, uuidStr);
                        updateStmt.executeUpdate();
                    }
                    return isFirstClear;
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error recording player stats: " + e.getMessage()));
                return false;
            }
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<List<TopStatRecord>> getTopStatRecords(@NotNull String arenaId, boolean byKills, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            List<TopStatRecord> results = new ArrayList<>();
            String column = byKills ? "kills" : "clears";
            String sql = "SELECT player_uuid, player_name, " + column + " AS stat_val "
                    + "FROM dungeon_player_stats WHERE arena_id = ? AND " + column + " > 0 "
                    + "ORDER BY " + column + " DESC LIMIT ?;";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, arenaId.toLowerCase());
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(new TopStatRecord(
                                UUID.fromString(rs.getString("player_uuid")),
                                rs.getString("player_name"),
                                rs.getInt("stat_val")
                        ));
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error fetching top stat records: " + e.getMessage()));
            }
            return results;
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<int[]> getPlayerStats(@NotNull String arenaId, @NotNull UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT kills, clears FROM dungeon_player_stats WHERE arena_id = ? AND player_uuid = ?;";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, arenaId.toLowerCase());
                stmt.setString(2, playerUuid.toString());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return new int[]{rs.getInt("kills"), rs.getInt("clears")};
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error fetching player stats: " + e.getMessage()));
            }
            return new int[]{0, 0};
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Void> resetArenaTop(@NotNull String arenaId) {
        return CompletableFuture.runAsync(() -> {
            String lower = arenaId.toLowerCase();
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement s1 = conn.prepareStatement("DELETE FROM dungeon_top_records WHERE arena_id = ?;")) {
                    s1.setString(1, lower);
                    s1.executeUpdate();
                }
                try (PreparedStatement s2 = conn.prepareStatement("DELETE FROM dungeon_player_stats WHERE arena_id = ?;")) {
                    s2.setString(1, lower);
                    s2.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error resetting arena top: " + e.getMessage()));
            }
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Void> resetPlayerTop(@NotNull UUID playerUuid, @Nullable String arenaId) {
        return CompletableFuture.runAsync(() -> {
            String uuidStr = playerUuid.toString();
            try (Connection conn = dataSource.getConnection()) {
                if (arenaId != null) {
                    try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM dungeon_player_stats WHERE player_uuid = ? AND arena_id = ?;")) {
                        stmt.setString(1, uuidStr);
                        stmt.setString(2, arenaId.toLowerCase());
                        stmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM dungeon_player_stats WHERE player_uuid = ?;")) {
                        stmt.setString(1, uuidStr);
                        stmt.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error resetting player top: " + e.getMessage()));
            }
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Map<String, Long>> loadPlayerCooldowns(@NotNull UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, Long> result = new HashMap<>();
            String sql = "SELECT arena_id, expires_at FROM dungeon_cooldowns WHERE player_uuid = ?;";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, playerUuid.toString());
                try (ResultSet rs = stmt.executeQuery()) {
                    long now = System.currentTimeMillis();
                    while (rs.next()) {
                        long expires = rs.getLong("expires_at");
                        if (expires > now) {
                            result.put(rs.getString("arena_id"), expires);
                        }
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error loading player cooldowns: " + e.getMessage()));
            }
            return result;
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Void> savePlayerCooldown(@NotNull UUID playerUuid, @NotNull String arenaId, long expiresAtMillis) {
        return CompletableFuture.runAsync(() -> {
            String lowerArena = arenaId.toLowerCase();
            String uuidStr = playerUuid.toString();
            try (Connection conn = dataSource.getConnection()) {
                if (expiresAtMillis <= System.currentTimeMillis()) {
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM dungeon_cooldowns WHERE player_uuid = ? AND arena_id = ?;")) {
                        del.setString(1, uuidStr);
                        del.setString(2, lowerArena);
                        del.executeUpdate();
                    }
                    return;
                }
                String sql = mysql
                        ? """
                        INSERT INTO dungeon_cooldowns (player_uuid, arena_id, expires_at)
                        VALUES (?, ?, ?)
                        ON DUPLICATE KEY UPDATE expires_at = VALUES(expires_at);
                        """
                        : """
                        INSERT INTO dungeon_cooldowns (player_uuid, arena_id, expires_at)
                        VALUES (?, ?, ?)
                        ON CONFLICT(player_uuid, arena_id) DO UPDATE SET expires_at = excluded.expires_at;
                        """;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, uuidStr);
                    stmt.setString(2, lowerArena);
                    stmt.setLong(3, expiresAtMillis);
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error saving player cooldown: " + e.getMessage()));
            }
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<PlayerLivesData> loadPlayerLives(
            @NotNull UUID playerUuid,
            int defaultStart,
            int defaultMax,
            int defaultRegenAmount,
            int defaultRegenInterval
    ) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT lives, max_lives, regen_amount, regen_interval_seconds, last_regen_at FROM dungeon_player_lives WHERE player_uuid = ?;";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, playerUuid.toString());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return new PlayerLivesData(
                                playerUuid,
                                rs.getInt("lives"),
                                rs.getInt("max_lives"),
                                rs.getInt("regen_amount"),
                                rs.getInt("regen_interval_seconds"),
                                rs.getLong("last_regen_at")
                        );
                    }
                }
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error loading player lives: " + e.getMessage()));
            }
            return new PlayerLivesData(
                    playerUuid,
                    defaultStart,
                    defaultMax,
                    defaultRegenAmount,
                    defaultRegenInterval,
                    System.currentTimeMillis()
            );
        }, asyncExecutor);
    }

    @NotNull
    public CompletableFuture<Void> savePlayerLives(@NotNull PlayerLivesData data) {
        return CompletableFuture.runAsync(() -> {
            String sql = mysql
                    ? """
                    INSERT INTO dungeon_player_lives (player_uuid, lives, max_lives, regen_amount, regen_interval_seconds, last_regen_at)
                    VALUES (?, ?, ?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE lives = VALUES(lives), max_lives = VALUES(max_lives),
                        regen_amount = VALUES(regen_amount), regen_interval_seconds = VALUES(regen_interval_seconds),
                        last_regen_at = VALUES(last_regen_at);
                    """
                    : """
                    INSERT INTO dungeon_player_lives (player_uuid, lives, max_lives, regen_amount, regen_interval_seconds, last_regen_at)
                    VALUES (?, ?, ?, ?, ?, ?)
                    ON CONFLICT(player_uuid) DO UPDATE SET lives = excluded.lives, max_lives = excluded.max_lives,
                        regen_amount = excluded.regen_amount, regen_interval_seconds = excluded.regen_interval_seconds,
                        last_regen_at = excluded.last_regen_at;
                    """;
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, data.getPlayerUuid().toString());
                stmt.setInt(2, data.getLives());
                stmt.setInt(3, data.getMaxLives());
                stmt.setInt(4, data.getRegenAmount());
                stmt.setInt(5, data.getRegenIntervalSeconds());
                stmt.setLong(6, data.getLastRegenAtMillis());
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getComponentLogger().error(Component.text("Error saving player lives: " + e.getMessage()));
            }
        }, asyncExecutor);
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        asyncExecutor.shutdown();
    }
}
