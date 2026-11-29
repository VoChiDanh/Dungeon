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
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class DatabaseManager {

    private final Dungeon plugin;
    private final File databaseFile;
    private HikariDataSource dataSource;
    private final ExecutorService asyncExecutor = Executors.newFixedThreadPool(2);

    public DatabaseManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        File dataDir = new File(plugin.getDataFolder(), "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.databaseFile = new File(dataDir, plugin.getConfigManager().getDatabaseFile());
    }

    public DatabaseManager(@NotNull Dungeon plugin, @NotNull File customDbFile) {
        this.plugin = plugin;
        this.databaseFile = customDbFile;
    }

    public void init() {
        HikariConfig config = new HikariConfig();
        config.setPoolName("Dungeon-HikariPool");
        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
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

    private void createTables() {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS dungeon_top_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    arena_id TEXT NOT NULL,
                    clear_time_seconds INTEGER NOT NULL,
                    player_names TEXT NOT NULL,
                    party_size INTEGER NOT NULL,
                    rank TEXT NOT NULL,
                    completed_at INTEGER NOT NULL
                );
                """;

        String createIndexSql = """
                CREATE INDEX IF NOT EXISTS idx_arena_time
                ON dungeon_top_records (arena_id, clear_time_seconds ASC);
                """;

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
            stmt.execute(createIndexSql);
        } catch (SQLException e) {
            plugin.getComponentLogger().error(Component.text("Error creating database schema: " + e.getMessage()));
        }
    }

    @NotNull
    public CompletableFuture<Void> saveRecord(@NotNull TopRecord record) {
        return CompletableFuture.runAsync(() -> {
            String sql = """
                    INSERT INTO dungeon_top_records (arena_id, clear_time_seconds, player_names, party_size, rank, completed_at)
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
        return CompletableFuture.supplyAsync(() -> {
            List<TopRecord> results = new ArrayList<>();
            String sql = """
                    SELECT id, arena_id, clear_time_seconds, player_names, party_size, rank, completed_at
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

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        asyncExecutor.shutdown();
    }
}
