package net.danh.dungeon.constant;

public final class PluginConstants {

    // Permissions
    public static final String PERMISSION_USER = "dungeon.use";
    public static final String PERMISSION_ADMIN = "dungeon.admin";

    // Default configuration values
    public static final int DEFAULT_TIME_LIMIT_SECONDS = 300;
    public static final int DEFAULT_MIN_PLAYERS = 1;
    public static final int DEFAULT_MAX_PLAYERS = 4;
    public static final int DEFAULT_LIVES_PER_PLAYER = 3;
    public static final int DEFAULT_WAVE_DELAY_SECONDS = 5;
    public static final int DEFAULT_COUNTDOWN_SECONDS = 5;
    public static final int DEFAULT_GRID_SPACING = 2000;

    // World names
    public static final String DEFAULT_SHARED_WORLD = "dungeon_instances_world";

    // Task intervals
    public static final long SESSION_TICK_INTERVAL_TICKS = 20L; // 1 second

    private PluginConstants() {
        // Constant class
    }
}
