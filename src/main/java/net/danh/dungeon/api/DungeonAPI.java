package net.danh.dungeon.api;

import java.util.Optional;
import java.util.UUID;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.condition.WaveConditionRegistry;
import net.danh.dungeon.api.mob.MobProviderRegistry;
import net.danh.dungeon.api.requirement.RequirementRegistry;
import net.danh.dungeon.api.reward.RewardProviderRegistry;
import net.danh.dungeon.manager.ArenaManager;
import net.danh.dungeon.manager.DungeonSessionManager;
import net.danh.dungeon.model.DungeonSession;
import org.jetbrains.annotations.NotNull;

public final class DungeonAPI {

    private static Dungeon plugin;

    private DungeonAPI() {
        // Utility class
    }

    public static void setPlugin(@NotNull Dungeon dungeonPlugin) {
        plugin = dungeonPlugin;
    }

    private static void ensureInitialized() {
        if (plugin == null) {
            throw new IllegalStateException("DungeonAPI has not been initialized yet!");
        }
    }

    @NotNull
    public static ArenaManager getArenaManager() {
        ensureInitialized();
        return plugin.getArenaManager();
    }

    @NotNull
    public static DungeonSessionManager getSessionManager() {
        ensureInitialized();
        return plugin.getSessionManager();
    }

    @NotNull
    public static MobProviderRegistry getMobProviderRegistry() {
        ensureInitialized();
        return plugin.getMobProviderRegistry();
    }

    @NotNull
    public static RewardProviderRegistry getRewardProviderRegistry() {
        ensureInitialized();
        return plugin.getRewardProviderRegistry();
    }

    @NotNull
    public static RequirementRegistry getRequirementRegistry() {
        ensureInitialized();
        return plugin.getRequirementRegistry();
    }

    @NotNull
    public static WaveConditionRegistry getWaveConditionRegistry() {
        ensureInitialized();
        return plugin.getWaveConditionRegistry();
    }

    @NotNull
    public static Optional<DungeonSession> getPlayerSession(@NotNull UUID playerUuid) {
        ensureInitialized();
        return plugin.getSessionManager().getSessionByPlayer(playerUuid);
    }
}
