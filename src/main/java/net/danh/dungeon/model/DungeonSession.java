package net.danh.dungeon.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonSession {

    private final UUID sessionId;
    private final DungeonArena arena;
    private DungeonState state;

    private final Map<UUID, DungeonPlayer> players = new ConcurrentHashMap<>();
    private final Set<UUID> aliveMobUuids = ConcurrentHashMap.newKeySet();

    private int currentWaveIndex = 0;
    private int currentStageIndex = 0;
    private final List<DungeonStage> stageQueue = new ArrayList<>();
    private final List<StageAction> activeStageActions = new ArrayList<>();
    private final Map<StageAction, int[]> actionTimers = new ConcurrentHashMap<>();
    private Integer pendingJumpStage = null;
    private Location checkpointLocation = null;
    private boolean victoryHandled = false;
    private int victoryCountdownSeconds = 0;
    private String bossBarFormat = "<gradient:#ffaa00:#ff5555><arena></gradient> <gray>| Wave <wave>/<total_waves> | <time>s | Mobs: <mobs></gray>";
    private int remainingTimeSeconds;
    private int waveCountdownSeconds;

    private Location originLocation;
    private World sessionWorld;
    private Object instanceContext; // GridCell for schematic mode

    private BossBar bossBar;

    public DungeonSession(@NotNull DungeonArena arena) {
        this.sessionId = UUID.randomUUID();
        this.arena = arena;
        this.state = DungeonState.IDLE;
        this.remainingTimeSeconds = arena.getTimeLimitSeconds();
        this.waveCountdownSeconds = 5;

        this.bossBar = BossBar.bossBar(
                Component.text("Dungeon: " + arena.getId()),
                1.0f,
                BossBar.Color.GREEN,
                BossBar.Overlay.PROGRESS
        );
    }

    @NotNull
    public UUID getSessionId() {
        return sessionId;
    }

    @NotNull
    public DungeonArena getArena() {
        return arena;
    }

    @NotNull
    public DungeonState getState() {
        return state;
    }

    public void setState(@NotNull DungeonState state) {
        this.state = state;
    }

    @NotNull
    public Map<UUID, DungeonPlayer> getPlayers() {
        return players;
    }

    public void addPlayer(@NotNull UUID uuid) {
        players.put(uuid, new DungeonPlayer(uuid, arena.getLivesPerPlayer()));
    }

    public void removePlayer(@NotNull UUID uuid) {
        players.remove(uuid);
    }

    public boolean hasPlayer(@NotNull UUID uuid) {
        return players.containsKey(uuid);
    }

    @NotNull
    public Collection<UUID> getPlayerUuids() {
        return players.keySet();
    }

    public int getAlivePlayerCount() {
        int count = 0;
        for (DungeonPlayer dp : players.values()) {
            if (!dp.isEliminated()) {
                count++;
            }
        }
        return count;
    }

    @NotNull
    public Set<UUID> getAliveMobUuids() {
        return aliveMobUuids;
    }

    public void addAliveMob(@NotNull UUID uuid) {
        aliveMobUuids.add(uuid);
    }

    public boolean removeAliveMob(@NotNull UUID uuid) {
        return aliveMobUuids.remove(uuid);
    }

    public int getAliveMobCount() {
        return aliveMobUuids.size();
    }

    public int getCurrentWaveIndex() {
        return currentWaveIndex;
    }

    public void setCurrentWaveIndex(int currentWaveIndex) {
        this.currentWaveIndex = currentWaveIndex;
    }

    public int getCurrentStageIndex() {
        return currentStageIndex;
    }

    public void setCurrentStageIndex(int currentStageIndex) {
        this.currentStageIndex = currentStageIndex;
    }

    @NotNull
    public List<DungeonStage> getStageQueue() {
        return stageQueue;
    }

    @NotNull
    public List<StageAction> getActiveStageActions() {
        return activeStageActions;
    }

    @NotNull
    public Map<StageAction, int[]> getActionTimers() {
        return actionTimers;
    }

    @Nullable
    public Integer getPendingJumpStage() {
        return pendingJumpStage;
    }

    public void setPendingJumpStage(@Nullable Integer pendingJumpStage) {
        this.pendingJumpStage = pendingJumpStage;
    }

    @Nullable
    public Location getCheckpointLocation() {
        return checkpointLocation;
    }

    public void setCheckpointLocation(@Nullable Location checkpointLocation) {
        this.checkpointLocation = checkpointLocation;
    }

    public boolean isVictoryHandled() {
        return victoryHandled;
    }

    public void setVictoryHandled(boolean victoryHandled) {
        this.victoryHandled = victoryHandled;
    }

    public int getVictoryCountdownSeconds() {
        return victoryCountdownSeconds;
    }

    public void setVictoryCountdownSeconds(int victoryCountdownSeconds) {
        this.victoryCountdownSeconds = victoryCountdownSeconds;
    }

    public void decrementVictoryCountdown() {
        if (this.victoryCountdownSeconds > 0) {
            this.victoryCountdownSeconds--;
        }
    }

    public void setBossBarFormat(@NotNull String bossBarFormat) {
        this.bossBarFormat = bossBarFormat;
    }

    @Nullable
    public DungeonWave getCurrentWave() {
        if (currentWaveIndex >= 0 && currentWaveIndex < arena.getWaves().size()) {
            return arena.getWaves().get(currentWaveIndex);
        }
        return null;
    }

    public int getRemainingTimeSeconds() {
        return remainingTimeSeconds;
    }

    public void decrementRemainingTime() {
        if (this.remainingTimeSeconds > 0) {
            this.remainingTimeSeconds--;
        }
    }

    public int getWaveCountdownSeconds() {
        return waveCountdownSeconds;
    }

    public void setWaveCountdownSeconds(int waveCountdownSeconds) {
        this.waveCountdownSeconds = waveCountdownSeconds;
    }

    public void decrementWaveCountdown() {
        if (this.waveCountdownSeconds > 0) {
            this.waveCountdownSeconds--;
        }
    }

    @Nullable
    public Location getOriginLocation() {
        return originLocation;
    }

    public void setOriginLocation(@Nullable Location originLocation) {
        this.originLocation = originLocation;
    }

    @Nullable
    public World getSessionWorld() {
        return sessionWorld;
    }

    public void setSessionWorld(@Nullable World sessionWorld) {
        this.sessionWorld = sessionWorld;
    }

    @Nullable
    public Object getInstanceContext() {
        return instanceContext;
    }

    public void setInstanceContext(@Nullable Object instanceContext) {
        this.instanceContext = instanceContext;
    }

    @NotNull
    public BossBar getBossBar() {
        return bossBar;
    }

    public void updateBossBar() {
        updateBossBar(bossBarFormat);
    }

    public void updateBossBar(@NotNull String format) {
        int totalWaves = arena.hasStages() ? stageQueue.size() : arena.getWaves().size();
        int currentWaveNum;
        if (arena.hasStages()) {
            currentWaveNum = (currentStageIndex >= 0 && currentStageIndex < stageQueue.size())
                    ? stageQueue.get(currentStageIndex).getStageNumber()
                    : 0;
        } else {
            DungeonWave wave = getCurrentWave();
            currentWaveNum = (wave != null) ? wave.getWaveNumber() : 0;
        }
        int aliveMobs = getAliveMobCount();

        float progress = 1.0f;
        if (arena.getTimeLimitSeconds() > 0) {
            progress = Math.max(0.0f, Math.min(1.0f, (float) remainingTimeSeconds / arena.getTimeLimitSeconds()));
        }

        Map<String, String> placeholders = Map.of(
                "arena", arena.getDisplayName(),
                "wave", String.valueOf(currentWaveNum),
                "total_waves", String.valueOf(totalWaves),
                "mobs", String.valueOf(aliveMobs),
                "time", TextUtil.formatTime(remainingTimeSeconds)
        );

        bossBar.name(TextUtil.parse(format, placeholders));
        bossBar.progress(progress);

        if (progress > 0.5f) {
            bossBar.color(BossBar.Color.GREEN);
        } else if (progress > 0.2f) {
            bossBar.color(BossBar.Color.YELLOW);
        } else {
            bossBar.color(BossBar.Color.RED);
        }
    }
}
