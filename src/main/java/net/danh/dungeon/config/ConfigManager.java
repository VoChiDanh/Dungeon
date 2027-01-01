package net.danh.dungeon.config;

import java.util.List;
import net.danh.dungeon.Dungeon;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;

public final class ConfigManager {

    private final Dungeon plugin;
    private final ConfigFile configFile;

    private int countdownSeconds = 10;
    private int defaultLives = 3;
    private boolean blockCommands = true;
    private boolean blockTeleportCommands = false;
    private List<String> allowedCommands = List.of("/dungeon", "/dg", "/party");
    private int livesDefaultMax = 3;
    private int livesDefaultStart = 3;
    private int livesRegenIntervalSeconds = 3600;
    private int livesRegenAmount = 1;
    private int gridSpacing = 2000;
    private String sharedWorldName = "dungeon_instances_world";
    private String defaultLanguage = "en";
    private boolean perPlayerLanguage = true;

    private String soundCountdown = "block.note_block.pling";
    private String soundDungeonStart = "entity.ender_dragon.growl";
    private String soundWaveStart = "entity.wither.spawn";
    private String soundWaveComplete = "ui.toast.challenge_complete";
    private String soundVictory = "ui.toast.challenge_complete";
    private String soundDefeat = "entity.wither.death";

    // Party settings
    private int partyMaxMembers = 4;
    private int partyInviteTimeoutSeconds = 60;
    private boolean partyAllowFriendlyFire = false;
    private double partyMaxJoinDistance = 50.0;
    private String partyRewardShareMode = "EQUAL";
    private boolean partyMobScalingEnabled = true;
    private double partyMobScalingPerPlayer = 0.5;

    // Speedrun rank settings
    private double speedrunRankSMinRatio = 0.60;
    private String speedrunRankSLabel = "<gradient:#ffd700:#ffaa00><bold>S</bold></gradient>";
    private double speedrunRankAMinRatio = 0.30;
    private String speedrunRankALabel = "<green><bold>A</bold></green>";
    private String speedrunRankBLabel = "<aqua><bold>B</bold></aqua>";

    // Leaderboard settings
    private int leaderboardMaxEntries = 10;
    private int leaderboardCacheTtlSeconds = 60;
    private String leaderboardDateFormat = "yyyy-MM-dd HH:mm";
    private String leaderboardTopAwardedTo = "ALL_MEMBERS";

    // Database settings
    private String databaseType = "sqlite";
    private String databaseFile = "dungeon_leaderboard.db";
    private String databaseHost = "localhost";
    private int databasePort = 3306;
    private String databaseName = "dungeon";
    private String databaseUsername = "root";
    private String databasePassword = "";
    private int dbMaxPoolSize = 5;
    private int dbMinIdle = 1;
    private long dbIdleTimeoutMs = 30000L;
    private long dbMaxLifetimeMs = 60000L;
    private long dbConnectionTimeoutMs = 10000L;

    public ConfigManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.configFile = new ConfigFile(plugin, "config.yml");
        load();
    }

    public void reload() {
        configFile.reload();
        load();
    }

    private void load() {
        FileConfiguration cfg = configFile.getConfig();
        this.countdownSeconds = cfg.getInt("gameplay.countdown-seconds", 10);
        this.defaultLives = Math.max(1, cfg.getInt("gameplay.default-lives", 3));
        this.blockCommands = cfg.getBoolean("gameplay.block-commands", true);
        this.blockTeleportCommands = cfg.getBoolean("gameplay.block-teleport-commands", false);
        List<String> allowed = cfg.getStringList("gameplay.allowed-commands");
        this.allowedCommands = allowed.isEmpty() ? List.of("/dungeon", "/dg", "/party") : allowed;
        this.livesDefaultMax = Math.max(1, cfg.getInt("lives.default-max-lives", 3));
        this.livesDefaultStart = Math.max(0, cfg.getInt("lives.default-start-lives", 3));
        this.livesRegenIntervalSeconds = Math.max(0, cfg.getInt("lives.regen-interval-seconds", 3600));
        this.livesRegenAmount = Math.max(0, cfg.getInt("lives.regen-amount", 1));
        this.gridSpacing = cfg.getInt("schematic-instance.grid-spacing", 2000);
        this.sharedWorldName = cfg.getString("schematic-instance.shared-world-name", "dungeon_instances_world");
        this.defaultLanguage = cfg.getString("language.default", "en");
        this.perPlayerLanguage = cfg.getBoolean("language.per-player-language", true);

        this.soundCountdown = cfg.getString("sounds.countdown", "block.note_block.pling");
        this.soundDungeonStart = cfg.getString("sounds.dungeon-start", "entity.ender_dragon.growl");
        this.soundWaveStart = cfg.getString("sounds.wave-start", "entity.wither.spawn");
        this.soundWaveComplete = cfg.getString("sounds.wave-complete", "ui.toast.challenge_complete");
        this.soundVictory = cfg.getString("sounds.victory", "ui.toast.challenge_complete");
        this.soundDefeat = cfg.getString("sounds.defeat", "entity.wither.death");

        this.partyMaxMembers = Math.max(1, cfg.getInt("party.max-members", 4));
        this.partyInviteTimeoutSeconds = Math.max(5, cfg.getInt("party.invite-timeout-seconds", 60));
        this.partyAllowFriendlyFire = cfg.getBoolean("party.allow-friendly-fire", false);
        this.partyMaxJoinDistance = Math.max(0.0, cfg.getDouble("party.max-join-distance", 50.0));
        this.partyRewardShareMode = cfg.getString("party.reward-share-mode", "EQUAL").toUpperCase();
        this.partyMobScalingEnabled = cfg.getBoolean("party.mob-scaling-enabled", true);
        this.partyMobScalingPerPlayer = Math.max(0.0, cfg.getDouble("party.mob-scaling-per-player", 0.5));

        this.speedrunRankSMinRatio = cfg.getDouble("speedrun.ranks.s.min-remaining-ratio", 0.60);
        this.speedrunRankSLabel = cfg.getString("speedrun.ranks.s.label", "<gradient:#ffd700:#ffaa00><bold>S</bold></gradient>");
        this.speedrunRankAMinRatio = cfg.getDouble("speedrun.ranks.a.min-remaining-ratio", 0.30);
        this.speedrunRankALabel = cfg.getString("speedrun.ranks.a.label", "<green><bold>A</bold></green>");
        this.speedrunRankBLabel = cfg.getString("speedrun.ranks.b.label", "<aqua><bold>B</bold></aqua>");

        this.leaderboardMaxEntries = Math.max(1, cfg.getInt("leaderboard.max-entries", 10));
        this.leaderboardCacheTtlSeconds = Math.max(0, cfg.getInt("leaderboard.cache-ttl-seconds", 60));
        this.leaderboardDateFormat = cfg.getString("leaderboard.date-format", "yyyy-MM-dd HH:mm");
        this.leaderboardTopAwardedTo = cfg.getString("leaderboard.top-awarded-to", "ALL_MEMBERS");

        this.databaseType = cfg.getString("database.type", "sqlite").toLowerCase();
        this.databaseFile = cfg.getString("database.file", "dungeon_leaderboard.db");
        this.databaseHost = cfg.getString("database.host", "localhost");
        this.databasePort = cfg.getInt("database.port", 3306);
        this.databaseName = cfg.getString("database.database", "dungeon");
        this.databaseUsername = cfg.getString("database.username", "root");
        this.databasePassword = cfg.getString("database.password", "");
        this.dbMaxPoolSize = Math.max(1, cfg.getInt("database.pool.maximum-pool-size", 5));
        this.dbMinIdle = Math.max(1, cfg.getInt("database.pool.minimum-idle", 1));
        this.dbIdleTimeoutMs = Math.max(1000L, cfg.getLong("database.pool.idle-timeout-ms", 30000L));
        this.dbMaxLifetimeMs = Math.max(1000L, cfg.getLong("database.pool.max-lifetime-ms", 60000L));
        this.dbConnectionTimeoutMs = Math.max(1000L, cfg.getLong("database.pool.connection-timeout-ms", 10000L));
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public int getDefaultLives() {
        return defaultLives;
    }

    public boolean isBlockCommands() {
        return blockCommands;
    }

    public boolean isBlockTeleportCommands() {
        return blockTeleportCommands;
    }

    @NotNull
    public List<String> getAllowedCommands() {
        return allowedCommands;
    }

    public int getLivesDefaultMax() {
        return livesDefaultMax;
    }

    public int getLivesDefaultStart() {
        return livesDefaultStart;
    }

    public int getLivesRegenIntervalSeconds() {
        return livesRegenIntervalSeconds;
    }

    public int getLivesRegenAmount() {
        return livesRegenAmount;
    }

    @NotNull
    public FileConfiguration getRawConfig() {
        return configFile.getConfig();
    }

    public int getGridSpacing() {
        return gridSpacing;
    }

    @NotNull
    public String getSharedWorldName() {
        return sharedWorldName;
    }

    @NotNull
    public String getDefaultLanguage() {
        return defaultLanguage;
    }

    public boolean isPerPlayerLanguage() {
        return perPlayerLanguage;
    }

    @NotNull
    public String getSoundCountdown() {
        return soundCountdown;
    }

    @NotNull
    public String getSoundDungeonStart() {
        return soundDungeonStart;
    }

    @NotNull
    public String getSoundWaveStart() {
        return soundWaveStart;
    }

    @NotNull
    public String getSoundWaveComplete() {
        return soundWaveComplete;
    }

    @NotNull
    public String getSoundVictory() {
        return soundVictory;
    }

    @NotNull
    public String getSoundDefeat() {
        return soundDefeat;
    }

    public int getPartyMaxMembers() {
        return partyMaxMembers;
    }

    public int getPartyInviteTimeoutSeconds() {
        return partyInviteTimeoutSeconds;
    }

    public boolean isPartyMobScalingEnabled() {
        return partyMobScalingEnabled;
    }

    public double getPartyMobScalingPerPlayer() {
        return partyMobScalingPerPlayer;
    }

    public double getSpeedrunRankSMinRatio() {
        return speedrunRankSMinRatio;
    }

    @NotNull
    public String getSpeedrunRankSLabel() {
        return speedrunRankSLabel;
    }

    public double getSpeedrunRankAMinRatio() {
        return speedrunRankAMinRatio;
    }

    @NotNull
    public String getSpeedrunRankALabel() {
        return speedrunRankALabel;
    }

    @NotNull
    public String getSpeedrunRankBLabel() {
        return speedrunRankBLabel;
    }

    public int getLeaderboardMaxEntries() {
        return leaderboardMaxEntries;
    }

    public int getLeaderboardCacheTtlSeconds() {
        return leaderboardCacheTtlSeconds;
    }

    @NotNull
    public String getLeaderboardDateFormat() {
        return leaderboardDateFormat;
    }

    @NotNull
    public String getLeaderboardTopAwardedTo() {
        return leaderboardTopAwardedTo;
    }

    public boolean isPartyAllowFriendlyFire() {
        return partyAllowFriendlyFire;
    }

    public double getPartyMaxJoinDistance() {
        return partyMaxJoinDistance;
    }

    @NotNull
    public String getPartyRewardShareMode() {
        return partyRewardShareMode;
    }

    @NotNull
    public String getDatabaseType() {
        return databaseType;
    }

    @NotNull
    public String getDatabaseFile() {
        return databaseFile;
    }

    @NotNull
    public String getDatabaseHost() {
        return databaseHost;
    }

    public int getDatabasePort() {
        return databasePort;
    }

    @NotNull
    public String getDatabaseName() {
        return databaseName;
    }

    @NotNull
    public String getDatabaseUsername() {
        return databaseUsername;
    }

    @NotNull
    public String getDatabasePassword() {
        return databasePassword;
    }

    public int getDbMaxPoolSize() {
        return dbMaxPoolSize;
    }

    public int getDbMinIdle() {
        return dbMinIdle;
    }

    public long getDbIdleTimeoutMs() {
        return dbIdleTimeoutMs;
    }

    public long getDbMaxLifetimeMs() {
        return dbMaxLifetimeMs;
    }

    public long getDbConnectionTimeoutMs() {
        return dbConnectionTimeoutMs;
    }
}
