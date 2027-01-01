package net.danh.dungeon.manager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.api.condition.WaveConditionProvider;
import net.danh.dungeon.api.event.DungeonEndEvent;
import net.danh.dungeon.api.event.DungeonMobSpawnEvent;
import net.danh.dungeon.api.event.DungeonPlayerJoinEvent;
import net.danh.dungeon.api.event.DungeonPlayerLeaveEvent;
import net.danh.dungeon.api.event.DungeonRewardDistributeEvent;
import net.danh.dungeon.api.event.DungeonStageCompleteEvent;
import net.danh.dungeon.api.event.DungeonStartEvent;
import net.danh.dungeon.api.event.DungeonWaveCompleteEvent;
import net.danh.dungeon.api.event.DungeonWaveStartEvent;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.api.mob.MobProvider;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.constant.PluginConstants;
import net.danh.dungeon.gui.LootChestGUI;
import net.danh.dungeon.instance.DungeonInstanceEngine;
import net.danh.dungeon.instance.SchematicInstanceEngine;
import net.danh.dungeon.instance.WorldInstanceEngine;
import net.danh.dungeon.model.ActionDefinition;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonPlayer;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonStage;
import net.danh.dungeon.model.DungeonState;
import net.danh.dungeon.model.DungeonWave;
import net.danh.dungeon.party.DungeonParty;
import net.danh.dungeon.util.SoundUtil;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonSessionManager {

    private final Dungeon plugin;
    private final WorldInstanceEngine worldEngine;
    private final SchematicInstanceEngine schematicEngine;

    private final Map<UUID, DungeonSession> activeSessions = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerToSession = new ConcurrentHashMap<>();
    private BukkitTask tickTask;

    public DungeonSessionManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.worldEngine = new WorldInstanceEngine(plugin);
        this.schematicEngine = new SchematicInstanceEngine(plugin);
        startTickTask();
    }

    private void startTickTask() {
        this.tickTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickSessions,
                PluginConstants.SESSION_TICK_INTERVAL_TICKS, PluginConstants.SESSION_TICK_INTERVAL_TICKS);
    }

    public void shutdown() {
        if (tickTask != null) {
            tickTask.cancel();
        }
        for (DungeonSession session : activeSessions.values()) {
            endSession(session, DungeonState.CLEANUP);
        }
        activeSessions.clear();
        playerToSession.clear();
    }

    @NotNull
    public DungeonInstanceEngine getEngine(@NotNull DungeonInstanceMode mode) {
        return (mode == DungeonInstanceMode.SCHEMATIC_BASED) ? schematicEngine : worldEngine;
    }

    @NotNull
    public Optional<DungeonSession> getSessionByPlayer(@NotNull UUID playerUuid) {
        UUID sessionId = playerToSession.get(playerUuid);
        if (sessionId != null) {
            return Optional.ofNullable(activeSessions.get(sessionId));
        }
        return Optional.empty();
    }

    @NotNull
    public Optional<DungeonSession> getSessionByMob(@NotNull UUID mobUuid) {
        for (DungeonSession session : activeSessions.values()) {
            if (session.getAliveMobUuids().contains(mobUuid)) {
                return Optional.of(session);
            }
        }
        return Optional.empty();
    }

    @NotNull
    public Optional<DungeonSession> getAvailableSession(@NotNull DungeonArena arena) {
        return getAvailableSessionForParty(arena, 1);
    }

    @NotNull
    public Optional<DungeonSession> getAvailableSessionForParty(@NotNull DungeonArena arena, int neededSlots) {
        for (DungeonSession s : activeSessions.values()) {
            if (s.getArena().getId().equalsIgnoreCase(arena.getId()) &&
                    (s.getState() == DungeonState.IDLE || s.getState() == DungeonState.WAITING)) {
                if (s.getPlayers().size() + neededSlots <= arena.getMaxPlayers()) {
                    return Optional.of(s);
                }
            }
        }
        return Optional.empty();
    }

    public boolean joinSession(@NotNull Player player, @NotNull DungeonArena arena) {
        if (!arena.isEnabled()) {
            plugin.getMessageManager().sendMessage(player, "dungeon.not-available");
            return false;
        }

        if (playerToSession.containsKey(player.getUniqueId())) {
            plugin.getMessageManager().sendMessage(player, "dungeon.already-in-game");
            return false;
        }

        if (plugin.getPartyProvider().isInParty(player.getUniqueId())) {
            if (!plugin.getPartyProvider().isPartyLeader(player.getUniqueId())) {
                plugin.getMessageManager().sendMessage(player, "dungeon.party-only-leader-can-join");
                return false;
            }

            List<UUID> memberUuids = plugin.getPartyProvider().getPartyMembers(player.getUniqueId());
            if (memberUuids.size() > arena.getMaxPlayers()) {
                plugin.getMessageManager().sendMessage(player, "dungeon.party-too-large");
                return false;
            }

            List<Player> members = new ArrayList<>();
            for (UUID mUuid : memberUuids) {
                Player member = Bukkit.getPlayer(mUuid);
                if (member == null) {
                    plugin.getMessageManager().sendMessage(player, "dungeon.party-member-offline");
                    return false;
                }
                if (playerToSession.containsKey(mUuid)) {
                    plugin.getMessageManager().sendMessage(player, "dungeon.party-member-already-in-game", Map.of("player", member.getName()));
                    return false;
                }
                if (plugin.getCooldownManager().isOnCooldown(mUuid, arena)) {
                    long remaining = plugin.getCooldownManager().getRemainingCooldownSeconds(mUuid, arena);
                    plugin.getMessageManager().sendMessage(player, "dungeon.party-member-on-cooldown",
                            Map.of("player", member.getName(), "time", String.valueOf(remaining)));
                    return false;
                }
                if (!plugin.getRequirementRegistry().checkRequirements(member, arena.getRequirementsSection())) {
                    plugin.getMessageManager().sendMessage(player, "dungeon.party-member-missing-requirements", Map.of("player", member.getName()));
                    return false;
                }
                if (arena.getRequiredLivesToJoin() > 0
                        && plugin.getLivesManager().getLives(mUuid) < arena.getRequiredLivesToJoin()) {
                    plugin.getMessageManager().sendMessage(player, "lives.not-enough");
                    return false;
                }
                double maxDist = plugin.getConfigManager().getPartyMaxJoinDistance();
                if (maxDist > 0 && (!member.getWorld().equals(player.getWorld())
                        || member.getLocation().distanceSquared(player.getLocation()) > maxDist * maxDist)) {
                    plugin.getMessageManager().sendMessage(player, "dungeon.party-member-too-far", Map.of("player", member.getName()));
                    return false;
                }
                members.add(member);
            }

            DungeonSession session = getAvailableSessionForParty(arena, members.size()).orElseGet(() -> {
                DungeonSession created = new DungeonSession(arena);
                activeSessions.put(created.getSessionId(), created);
                return created;
            });

            DungeonInstanceEngine engine = getEngine(arena.getInstanceMode());
            Location lobby = engine.getLobbyLocation(session);

            for (Player member : members) {
                DungeonPlayerJoinEvent joinEvent = new DungeonPlayerJoinEvent(session, member);
                Bukkit.getPluginManager().callEvent(joinEvent);
                if (joinEvent.isCancelled()) {
                    continue;
                }
                plugin.getRequirementRegistry().consumeRequirements(member, arena.getRequirementsSection());
                session.addPlayer(member.getUniqueId());
                playerToSession.put(member.getUniqueId(), session.getSessionId());

                member.teleport(lobby);
                member.showBossBar(session.getBossBar());
                plugin.getMessageManager().sendMessage(member, "dungeon.joined", Map.of("arena", arena.getDisplayName()));
            }

            session.updateBossBar();

            if (session.getState() == DungeonState.IDLE) {
                session.setState(DungeonState.WAITING);
                session.setWaveCountdownSeconds(plugin.getConfigManager().getCountdownSeconds());
            }

            return true;
        }

        // Solo join
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), arena)) {
            long remaining = plugin.getCooldownManager().getRemainingCooldownSeconds(player.getUniqueId(), arena);
            plugin.getMessageManager().sendMessage(player, "dungeon.arena-on-cooldown", Map.of("time", String.valueOf(remaining)));
            return false;
        }

        if (!plugin.getRequirementRegistry().checkRequirements(player, arena.getRequirementsSection())) {
            return false;
        }
        if (arena.getRequiredLivesToJoin() > 0
                && plugin.getLivesManager().getLives(player.getUniqueId()) < arena.getRequiredLivesToJoin()) {
            plugin.getMessageManager().sendMessage(player, "lives.not-enough");
            return false;
        }

        DungeonSession session = getAvailableSession(arena).orElseGet(() -> {
            DungeonSession created = new DungeonSession(arena);
            activeSessions.put(created.getSessionId(), created);
            return created;
        });

        DungeonPlayerJoinEvent joinEvent = new DungeonPlayerJoinEvent(session, player);
        Bukkit.getPluginManager().callEvent(joinEvent);
        if (joinEvent.isCancelled()) {
            return false;
        }

        plugin.getRequirementRegistry().consumeRequirements(player, arena.getRequirementsSection());

        session.addPlayer(player.getUniqueId());
        playerToSession.put(player.getUniqueId(), session.getSessionId());

        DungeonInstanceEngine engine = getEngine(arena.getInstanceMode());
        Location lobby = engine.getLobbyLocation(session);
        player.teleport(lobby);

        player.showBossBar(session.getBossBar());
        session.updateBossBar();

        plugin.getMessageManager().sendMessage(player, "dungeon.joined", Map.of("arena", arena.getDisplayName()));

        if (session.getState() == DungeonState.IDLE) {
            session.setState(DungeonState.WAITING);
            session.setWaveCountdownSeconds(plugin.getConfigManager().getCountdownSeconds());
        }

        return true;
    }

    public void leaveSession(@NotNull Player player) {
        UUID pId = player.getUniqueId();
        DungeonSession session = getSessionByPlayer(pId).orElse(null);
        if (session == null) {
            plugin.getMessageManager().sendMessage(player, "dungeon.not-in-game");
            return;
        }

        DungeonPlayerLeaveEvent leaveEvent = new DungeonPlayerLeaveEvent(session, player);
        Bukkit.getPluginManager().callEvent(leaveEvent);

        session.removePlayer(pId);
        playerToSession.remove(pId);
        if (player.getGameMode() == GameMode.SPECTATOR) {
            player.setGameMode(GameMode.SURVIVAL);
        }
        if (session.getState() == DungeonState.RUNNING) {
            if (session.getArena().isCooldownOnLeave()) {
                plugin.getCooldownManager().applyCooldown(pId, session.getArena());
            }
            if (session.getArena().getLivesDeductedOnLeave() > 0) {
                plugin.getLivesManager().reduceLives(pId, session.getArena().getLivesDeductedOnLeave());
            }
        }
        player.hideBossBar(session.getBossBar());

        if (plugin.getSnapshotManager().hasSnapshot(pId)) {
            plugin.getSnapshotManager().restoreSnapshot(player);
        }

        Location exitLoc = session.getArena().getExitLocation();
        if (exitLoc != null && exitLoc.getWorld() != null) {
            player.teleport(exitLoc);
        } else {
            player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
        }

        plugin.getMessageManager().sendMessage(player, "dungeon.left");

        if (session.getPlayers().isEmpty()) {
            endSession(session, DungeonState.CLEANUP);
        }
    }

    private void tickSessions() {
        for (DungeonSession session : activeSessions.values()) {
            switch (session.getState()) {
                case WAITING -> tickWaiting(session);
                case STARTING -> tickStarting(session);
                case RUNNING -> tickRunning(session);
                case NEXT_WAVE_COUNTDOWN -> tickNextWaveCountdown(session);
                case VICTORY -> tickVictoryDelay(session);
                case DEFEAT -> endSession(session, DungeonState.DEFEAT);
                case CLEANUP -> endSession(session, DungeonState.CLEANUP);
                default -> {
                }
            }
        }
    }

    private void tickWaiting(@NotNull DungeonSession session) {
        if (session.getPlayers().size() < session.getArena().getMinPlayers()) {
            return;
        }

        int cd = session.getWaveCountdownSeconds();
        if (cd > 0) {
            for (UUID pId : session.getPlayerUuids()) {
                Player p = Bukkit.getPlayer(pId);
                if (p != null) {
                    SoundUtil.playSound(p, plugin.getConfigManager().getSoundCountdown());
                }
            }
            session.decrementWaveCountdown();
        } else {
            session.setState(DungeonState.STARTING);
        }
    }

    private void tickStarting(@NotNull DungeonSession session) {
        DungeonStartEvent startEvent = new DungeonStartEvent(session);
        Bukkit.getPluginManager().callEvent(startEvent);
        if (startEvent.isCancelled()) {
            session.setState(DungeonState.WAITING);
            return;
        }

        DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
        engine.setupSession(session).thenAccept(origin -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                Location startLoc = engine.getStartLocation(session);
                for (UUID pId : session.getPlayerUuids()) {
                    Player p = Bukkit.getPlayer(pId);
                    if (p != null) {
                        if (session.getArena().getRules().saveAndRestoreInventory()) {
                            plugin.getSnapshotManager().takeSnapshot(p, true);
                        }
                        p.teleport(startLoc);
                        SoundUtil.playSound(p, plugin.getConfigManager().getSoundDungeonStart());
                        plugin.getMessageManager().sendMessage(p, "dungeon.game-started");
                    }
                }
                session.setState(DungeonState.RUNNING);
                session.setCurrentWaveIndex(0);
                session.setBossBarFormat(plugin.getConfigManager().getRawConfig().getString(
                        "bossbar.format",
                        "<gradient:#ffaa00:#ff5555><arena></gradient> <gray>| Wave <wave>/<total_waves> | <time>s | Mobs: <mobs></gray>"));
                for (UUID pId : session.getPlayerUuids()) {
                    Player p = Bukkit.getPlayer(pId);
                    if (p != null) {
                        for (String cmd : session.getArena().getCommandsOnStart()) {
                            String parsed = plugin.getPlaceholderAPIHook().parse(p, cmd.replace("%player%", p.getName()));
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
                        }
                    }
                }
                if (session.getArena().isForceDaylightAndClearWeather() && session.getSessionWorld() != null) {
                    session.getSessionWorld().setTime(6000L);
                    session.getSessionWorld().setStorm(false);
                    session.getSessionWorld().setThundering(false);
                }
                if (session.getArena().hasStages()) {
                    initStageQueue(session);
                    startCurrentStage(session);
                } else {
                    startWave(session);
                }
            });
        }).exceptionally(ex -> {
            plugin.getComponentLogger().error(net.kyori.adventure.text.Component.text("Failed to setup session: " + ex.getMessage()));
            endSession(session, DungeonState.CLEANUP);
            return null;
        });
    }

    private void startWave(@NotNull DungeonSession session) {
        DungeonWave wave = session.getCurrentWave();
        if (wave == null) {
            session.setState(DungeonState.VICTORY);
            return;
        }

        DungeonWaveStartEvent waveEvent = new DungeonWaveStartEvent(session, wave);
        Bukkit.getPluginManager().callEvent(waveEvent);

        for (UUID pId : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(pId);
            if (p != null) {
                SoundUtil.playSound(p, plugin.getConfigManager().getSoundWaveStart());
                plugin.getMessageManager().sendMessage(p, "dungeon.wave-incoming",
                        Map.of("wave", String.valueOf(wave.getWaveNumber()), "seconds", String.valueOf(wave.getDelaySeconds())));
            }
        }

        // Lock Boss Seal gates if configured for this wave
        for (DungeonGate gate : session.getArena().getGates()) {
            if (gate.getLockAtWave() == wave.getWaveNumber()) {
                gate.close(session.getOriginLocation());
                for (UUID pId : session.getPlayerUuids()) {
                    Player p = Bukkit.getPlayer(pId);
                    if (p != null) {
                        plugin.getMessageManager().sendMessage(p, "dungeon.gate-locked", Map.of("gate", gate.getId()));
                    }
                }
            }
        }

        // Notify WaveConditionProvider if any
        Optional<WaveConditionProvider> condProvider = plugin.getWaveConditionRegistry().getProvider(wave.getConditionType());
        condProvider.ifPresent(cp -> cp.onWaveStart(session, wave));

        Bukkit.getScheduler().runTaskLater(plugin, () -> spawnWaveMobs(session, wave), wave.getDelaySeconds() * 20L);
    }

    private void spawnWaveMobs(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        if (session.getState() != DungeonState.RUNNING) return;

        DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
        List<Location> spawnerLocs = engine.resolveSpawners(session, wave.getSpawners());
        if (spawnerLocs.isEmpty()) {
            Location startLoc = engine.getStartLocation(session);
            spawnerLocs.add(startLoc);
        }

        int spawnerIdx = 0;
        int partySize = Math.max(1, session.getPlayerUuids().size());
        boolean scaleEnabled = plugin.getConfigManager().isPartyMobScalingEnabled();
        double scalePerPlayer = plugin.getConfigManager().getPartyMobScalingPerPlayer();
        for (DungeonMobSpec spec : wave.getMobs()) {
            MobProvider provider = plugin.getMobProviderRegistry().getProvider(spec.providerId())
                    .orElseGet(() -> plugin.getMobProviderRegistry().getProvider("VANILLA").orElseThrow());

            int scaledAmount = (!scaleEnabled || partySize <= 1)
                    ? spec.amount()
                    : (int) Math.round(spec.amount() * (1.0 + (partySize - 1) * scalePerPlayer));
            for (int i = 0; i < scaledAmount; i++) {
                Location spawnLoc = spawnerLocs.get(spawnerIdx % spawnerLocs.size());
                spawnerIdx++;

                provider.spawnMob(spawnLoc, spec).thenAccept(optEntity -> {
                    optEntity.ifPresent(entity -> {
                        DungeonMobSpawnEvent spawnEvent = new DungeonMobSpawnEvent(session, spec, spawnLoc, entity);
                        Bukkit.getPluginManager().callEvent(spawnEvent);
                        if (spawnEvent.isCancelled()) {
                            entity.remove();
                        } else {
                            session.addAliveMob(entity.getUniqueId());
                            session.updateBossBar();
                        }
                    });
                });
            }
        }
    }

    private void tickRunning(@NotNull DungeonSession session) {
        session.decrementRemainingTime();
        session.updateBossBar();

        if (session.getRemainingTimeSeconds() <= 0) {
            session.setState(DungeonState.DEFEAT);
            return;
        }

        if (session.getAlivePlayerCount() <= 0) {
            session.setState(DungeonState.DEFEAT);
            return;
        }

        if (session.getArena().hasStages()) {
            tickStages(session);
            return;
        }

        DungeonWave wave = session.getCurrentWave();
        if (wave == null) {
            session.setState(DungeonState.VICTORY);
            return;
        }

        // Check completion condition
        WaveConditionProvider condProvider = plugin.getWaveConditionRegistry().getProvider(wave.getConditionType())
                .orElseGet(() -> plugin.getWaveConditionRegistry().getProvider("KILL_ALL").orElseThrow());

        if (condProvider.isWaveComplete(session, wave)) {
            condProvider.onWaveEnd(session, wave);
            DungeonWaveCompleteEvent completeEvent = new DungeonWaveCompleteEvent(session, wave);
            Bukkit.getPluginManager().callEvent(completeEvent);

            for (UUID pId : session.getPlayerUuids()) {
                Player p = Bukkit.getPlayer(pId);
                if (p != null) {
                    SoundUtil.playSound(p, plugin.getConfigManager().getSoundWaveComplete());
                    plugin.getMessageManager().sendMessage(p, "dungeon.wave-cleared", Map.of("wave", String.valueOf(wave.getWaveNumber())));
                }
            }

            // Open gates & unlock boss seals if needed
            for (DungeonGate gate : session.getArena().getGates()) {
                if (gate.getOpenAtWave() == wave.getWaveNumber() || gate.getLockAtWave() == wave.getWaveNumber()) {
                    gate.open(session.getOriginLocation());
                    for (UUID pId : session.getPlayerUuids()) {
                        Player p = Bukkit.getPlayer(pId);
                        if (p != null) {
                            plugin.getMessageManager().sendMessage(p, "dungeon.gate-unlocked", Map.of("gate", gate.getId()));
                        }
                    }
                }
            }

            if (session.getCurrentWaveIndex() + 1 < session.getArena().getWaves().size()) {
                session.setState(DungeonState.NEXT_WAVE_COUNTDOWN);
                session.setWaveCountdownSeconds(5);
            } else {
                session.setState(DungeonState.VICTORY);
            }
        }
    }

    private void tickNextWaveCountdown(@NotNull DungeonSession session) {
        int cd = session.getWaveCountdownSeconds();
        if (cd > 0) {
            session.decrementWaveCountdown();
        } else {
            session.setCurrentWaveIndex(session.getCurrentWaveIndex() + 1);
            session.setState(DungeonState.RUNNING);
            startWave(session);
        }
    }

    private void initStageQueue(@NotNull DungeonSession session) {
        List<DungeonStage> queue = new ArrayList<>(session.getArena().getStages());
        if (session.getArena().isRandomizeStages() && queue.size() > 2) {
            List<DungeonStage> middle = queue.subList(1, queue.size() - 1);
            Collections.shuffle(middle);
        }
        session.getStageQueue().clear();
        session.getStageQueue().addAll(queue);
        session.setCurrentStageIndex(0);
    }

    private void startCurrentStage(@NotNull DungeonSession session) {
        StageActionContext ctx = new StageActionContext(plugin, session);
        while (session.getCurrentStageIndex() < session.getStageQueue().size()) {
            DungeonStage stage = session.getStageQueue().get(session.getCurrentStageIndex());
            if (stage.getChance() < 100.0 && ThreadLocalRandom.current().nextDouble(100.0) >= stage.getChance()) {
                session.setCurrentStageIndex(session.getCurrentStageIndex() + 1);
                continue;
            }
            session.getActiveStageActions().clear();
            session.getActionTimers().clear();
            session.setPendingJumpStage(null);
            for (ActionDefinition def : stage.getActions()) {
                Optional<StageActionProvider> providerOpt = plugin.getStageActionRegistry().getProvider(def.type());
                if (providerOpt.isPresent()) {
                    StageAction action = providerOpt.get().create(def.id(), def.config());
                    session.getActiveStageActions().add(action);
                    int timeLimit = def.config().getInt("time_limit", -1);
                    int timePenalty = Math.max(0, def.config().getInt("time_penalty", 1));
                    session.getActionTimers().put(action, new int[]{timeLimit, timePenalty, 0});
                    action.start(ctx);
                }
            }
            return;
        }
        session.setState(DungeonState.VICTORY);
    }

    private void tickStages(@NotNull DungeonSession session) {
        List<StageAction> actions = session.getActiveStageActions();
        if (actions.isEmpty()) {
            advanceStage(session);
            return;
        }
        StageActionContext ctx = new StageActionContext(plugin, session);
        boolean allCompleted = true;
        for (StageAction action : actions) {
            action.tick(ctx);
            int[] timer = session.getActionTimers().get(action);
            if (timer != null && timer[0] > 0 && !action.isCompleted()) {
                timer[2]++;
                if (timer[2] >= timer[0]) {
                    timer[2] = 0;
                    int penalty = timer[1];
                    if (penalty > 0) {
                        for (UUID pId : session.getPlayerUuids()) {
                            plugin.getLivesManager().reduceLives(pId, penalty);
                            DungeonPlayer dp = session.getPlayers().get(pId);
                            if (dp != null) {
                                for (int k = 0; k < penalty; k++) {
                                    dp.decrementLife();
                                }
                            }
                        }
                        if (session.getAlivePlayerCount() <= 0) {
                            action.cleanup(ctx);
                            session.setState(DungeonState.DEFEAT);
                            return;
                        }
                    } else {
                        action.cleanup(ctx);
                        session.setState(DungeonState.DEFEAT);
                        return;
                    }
                }
            }
            if (action.isFailed()) {
                session.setState(DungeonState.DEFEAT);
                return;
            }
            if (!action.isCompleted()) {
                allCompleted = false;
            }
        }
        if (allCompleted) {
            for (StageAction action : actions) {
                action.cleanup(ctx);
            }
            actions.clear();
            advanceStage(session);
        }
    }

    private void advanceStage(@NotNull DungeonSession session) {
        if (session.getCurrentStageIndex() >= 0 && session.getCurrentStageIndex() < session.getStageQueue().size()) {
            int completedStageNum = session.getStageQueue().get(session.getCurrentStageIndex()).getStageNumber();
            Bukkit.getPluginManager().callEvent(new DungeonStageCompleteEvent(session, completedStageNum));
        }
        Integer jumpTarget = session.getPendingJumpStage();
        if (jumpTarget != null) {
            session.setPendingJumpStage(null);
            for (int i = 0; i < session.getStageQueue().size(); i++) {
                if (session.getStageQueue().get(i).getStageNumber() == jumpTarget) {
                    session.setCurrentStageIndex(i);
                    startCurrentStage(session);
                    return;
                }
            }
        }
        session.setCurrentStageIndex(session.getCurrentStageIndex() + 1);
        startCurrentStage(session);
    }

    public void handleMobDeath(@NotNull Entity entity) {
        for (DungeonSession session : activeSessions.values()) {
            if (session.getArena().hasStages() && !session.getActiveStageActions().isEmpty()) {
                StageActionContext ctx = new StageActionContext(plugin, session);
                for (StageAction action : session.getActiveStageActions()) {
                    action.onMobDeath(ctx, entity);
                }
            }
            if (session.removeAliveMob(entity.getUniqueId())) {
                if (entity instanceof LivingEntity living && living.getKiller() != null) {
                    DungeonPlayer dp = session.getPlayers().get(living.getKiller().getUniqueId());
                    if (dp != null) {
                        dp.incrementKill();
                    }
                }
                session.updateBossBar();
                break;
            }
        }
    }

    public void handlePlayerDeath(@NotNull Player player) {
        DungeonSession session = getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session == null) return;

        DungeonPlayer dp = session.getPlayers().get(player.getUniqueId());
        if (dp == null) return;

        dp.decrementLife();
        if (session.getArena().getLivesDeductedPerDeath() > 0) {
            plugin.getLivesManager().reduceLives(player.getUniqueId(), session.getArena().getLivesDeductedPerDeath());
        }

        plugin.getMessageManager().sendMessage(player, "dungeon.player-lost-life",
                Map.of("player", player.getName(), "lives", String.valueOf(dp.getCurrentLives())));

        if (dp.isEliminated()) {
            String outAction = session.getArena().getOutOfLivesAction();
            if ("SPECTATE".equalsIgnoreCase(outAction)) {
                player.setGameMode(GameMode.SPECTATOR);
                DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
                player.teleport(engine.getStartLocation(session));
            } else if ("FAIL".equalsIgnoreCase(outAction)) {
                session.setState(DungeonState.DEFEAT);
            } else {
                Location exitLoc = session.getArena().getExitLocation();
                if (exitLoc != null && exitLoc.getWorld() != null) {
                    player.teleport(exitLoc);
                }
                player.hideBossBar(session.getBossBar());
            }
        } else {
            Location respawn = session.getCheckpointLocation();
            if (respawn == null) {
                DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
                respawn = engine.getStartLocation(session);
            }
            player.teleport(respawn);
        }

        if (session.getAlivePlayerCount() <= 0) {
            session.setState(DungeonState.DEFEAT);
        }
    }

    private void tickVictoryDelay(@NotNull DungeonSession session) {
        if (!session.isVictoryHandled()) {
            session.setVictoryHandled(true);
            DungeonEndEvent endEvent = new DungeonEndEvent(session, DungeonState.VICTORY);
            Bukkit.getPluginManager().callEvent(endEvent);
            distributeRewards(session);

            int delay = session.getArena().getKickDelayAfterFinish();
            if (delay <= 0) {
                endSession(session, DungeonState.CLEANUP);
                return;
            }
            session.setVictoryCountdownSeconds(delay);
            return;
        }

        int rem = session.getVictoryCountdownSeconds();
        if (rem <= 0) {
            endSession(session, DungeonState.CLEANUP);
            return;
        }

        String displayType = plugin.getConfigManager().getRawConfig()
                .getString("gameplay.kick-countdown.display-type", "ACTIONBAR").toUpperCase();
        Map<String, String> ph = Map.of("seconds", String.valueOf(rem));
        for (UUID pId : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(pId);
            if (p == null) continue;
            switch (displayType) {
                case "ACTIONBAR" -> p.sendActionBar(plugin.getLanguageManager().getMessage("dungeon.kick-countdown", p, ph));
                case "TITLE" -> plugin.getMessageManager().sendTitle(p, "dungeon.kick-countdown", "dungeon.kick-countdown-sub", ph);
                case "CHAT" -> plugin.getMessageManager().sendMessage(p, "dungeon.kick-countdown", ph);
                default -> {
                }
            }
        }
        session.decrementVictoryCountdown();
    }

    public void endSession(@NotNull DungeonSession session, @NotNull DungeonState state) {
        if (activeSessions.remove(session.getSessionId()) == null && state == DungeonState.CLEANUP) {
            return;
        }
        session.setState(state);
        if (!session.isVictoryHandled()) {
            DungeonEndEvent endEvent = new DungeonEndEvent(session, state);
            Bukkit.getPluginManager().callEvent(endEvent);
        }

        if (state == DungeonState.VICTORY && !session.isVictoryHandled()) {
            distributeRewards(session);
        } else if (state == DungeonState.DEFEAT) {
            for (UUID pId : session.getPlayerUuids()) {
                if (session.getArena().isCooldownOnLeave()) {
                    plugin.getCooldownManager().applyCooldown(pId, session.getArena());
                }
                if (session.getArena().getLivesDeductedOnFail() > 0) {
                    plugin.getLivesManager().reduceLives(pId, session.getArena().getLivesDeductedOnFail());
                }
                Player p = Bukkit.getPlayer(pId);
                if (p != null) {
                    SoundUtil.playSound(p, plugin.getConfigManager().getSoundDefeat());
                    plugin.getMessageManager().sendMessage(p, "dungeon.defeat");
                }
            }
        }

        // Cleanup stage actions & entities
        if (!session.getActiveStageActions().isEmpty()) {
            StageActionContext ctx = new StageActionContext(plugin, session);
            for (StageAction action : session.getActiveStageActions()) {
                action.cleanup(ctx);
            }
            session.getActiveStageActions().clear();
        }
        for (UUID mobId : session.getAliveMobUuids()) {
            Entity ent = Bukkit.getEntity(mobId);
            if (ent != null) {
                ent.remove();
            }
        }
        session.getAliveMobUuids().clear();

        // Return players to exit
        Location exitLoc = session.getArena().getExitLocation();
        for (UUID pId : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(pId);
            if (p != null) {
                p.hideBossBar(session.getBossBar());
                if (p.getGameMode() == GameMode.SPECTATOR) {
                    p.setGameMode(GameMode.SURVIVAL);
                }
                if (plugin.getSnapshotManager().hasSnapshot(pId)) {
                    plugin.getSnapshotManager().restoreSnapshot(p);
                }
                if (exitLoc != null && exitLoc.getWorld() != null) {
                    p.teleport(exitLoc);
                } else {
                    p.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                }
            }
            playerToSession.remove(pId);
        }
        session.getPlayers().clear();

        // Instance cleanup
        DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
        engine.cleanupSession(session);
    }

    private void distributeRewards(@NotNull DungeonSession session) {
        int totalTime = session.getArena().getTimeLimitSeconds();
        int remainingTime = Math.max(0, session.getRemainingTimeSeconds());
        int clearTimeSeconds = Math.max(1, totalTime - remainingTime);

        double ratio = (totalTime > 0) ? ((double) remainingTime / totalTime) : 0.0;
        String rank;
        if (ratio >= plugin.getConfigManager().getSpeedrunRankSMinRatio()) {
            rank = plugin.getConfigManager().getSpeedrunRankSLabel();
        } else if (ratio >= plugin.getConfigManager().getSpeedrunRankAMinRatio()) {
            rank = plugin.getConfigManager().getSpeedrunRankALabel();
        } else {
            rank = plugin.getConfigManager().getSpeedrunRankBLabel();
        }

        int minutes = clearTimeSeconds / 60;
        int seconds = clearTimeSeconds % 60;
        String formattedTime = String.format("%02d:%02d", minutes, seconds);

        // Record victory in Leaderboard database & Discord webhook
        plugin.getTopManager().recordVictory(session, clearTimeSeconds, rank);
        List<String> playerNames = new ArrayList<>();
        for (UUID pId : session.getPlayerUuids()) {
            Player online = Bukkit.getPlayer(pId);
            if (online != null) {
                playerNames.add(online.getName());
            }
        }
        String rankPlain = TextUtil.toPlainText(TextUtil.parse(rank));
        plugin.getDiscordWebhookService().sendVictoryNotification(
                session.getArena().getId(), formattedTime, rankPlain, String.join(", ", playerNames));

        // Apply arena cooldowns & record stats / commands to all players in the session
        for (UUID pId : session.getPlayerUuids()) {
            plugin.getCooldownManager().applyCooldown(pId, session.getArena());
            if (session.getArena().getLivesDeductedOnClear() > 0) {
                plugin.getLivesManager().reduceLives(pId, session.getArena().getLivesDeductedOnClear());
            }
            Player p = Bukkit.getPlayer(pId);
            if (p != null) {
                if (p.hasPermission("dungeon.top.ignore")) {
                    for (String cmd : session.getArena().getCommandsOnFinish()) {
                        String parsed = plugin.getPlaceholderAPIHook().parse(p, cmd.replace("%player%", p.getName()));
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
                    }
                    continue;
                }
                DungeonPlayer dp = session.getPlayers().get(pId);
                int kills = dp != null ? dp.getKillCount() : 0;
                plugin.getTopManager().recordPlayerClear(session.getArena().getId(), pId, p.getName(), kills)
                        .thenAccept(isFirst -> Bukkit.getScheduler().runTask(plugin, () -> {
                            for (String cmd : session.getArena().getCommandsOnFinish()) {
                                String parsed = plugin.getPlaceholderAPIHook().parse(p, cmd.replace("%player%", p.getName()));
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
                            }
                            if (isFirst) {
                                for (String cmd : session.getArena().getCommandsOnFirstFinish()) {
                                    String parsed = plugin.getPlaceholderAPIHook().parse(p, cmd.replace("%player%", p.getName()));
                                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
                                }
                            }
                        }));
            }
        }

        boolean isParty = session.getPlayerUuids().size() > 1;
        boolean leaderOnly = isParty && "LEADER_ONLY".equalsIgnoreCase(plugin.getConfigManager().getPartyRewardShareMode());
        UUID partyLeaderUuid = isParty ? plugin.getPartyProvider().getPartyLeader(session.getPlayerUuids().iterator().next()) : null;

        ConfigurationSection rewardsSec = session.getArena().getRewardsSection();
        for (UUID pId : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(pId);
            if (p == null) continue;

            SoundUtil.playSound(p, plugin.getConfigManager().getSoundVictory());
            spawnVictoryFirework(p.getLocation());

            plugin.getMessageManager().sendTitle(p, "dungeon.victory-title", "dungeon.victory-subtitle",
                    Map.of("rank", rank, "time", formattedTime, "arena", session.getArena().getDisplayName()));

            plugin.getMessageManager().sendMessage(p, "dungeon.victory",
                    Map.of("arena", session.getArena().getDisplayName(), "rank", rank, "time", formattedTime));

            if (rewardsSec != null && rewardsSec.contains("pool")) {
                if (!leaderOnly || (partyLeaderUuid != null && partyLeaderUuid.equals(pId))) {
                    plugin.getRewardRollManager().deliverPoolRewards(p, rewardsSec, isParty, clearTimeSeconds);
                }
            }

            DungeonRewardDistributeEvent event = new DungeonRewardDistributeEvent(session, p);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) continue;

            if (rewardsSec != null) {
                for (String key : rewardsSec.getKeys(false)) {
                    ConfigurationSection rSec = rewardsSec.getConfigurationSection(key);
                    if (rSec == null) continue;

                    String providerId = rSec.getString("provider", key).toUpperCase();
                    Optional<RewardProvider> opt = plugin.getRewardProviderRegistry().getProvider(providerId);
                    opt.ifPresent(rp -> rp.giveReward(p, rSec));
                }
            }

            ConfigurationSection lootChestSec = session.getArena().getLootChestSection();
            if (lootChestSec != null && lootChestSec.getBoolean("enabled", false)) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (p.isOnline()) {
                        new LootChestGUI(plugin, p, session.getArena(), rank).open();
                    }
                });
            }
        }
    }

    private void spawnVictoryFirework(@NotNull Location loc) {
        World world = loc.getWorld();
        if (world == null) return;
        Firework fw = world.spawn(loc, Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .withColor(Color.YELLOW, Color.RED, Color.GREEN)
                .withFade(Color.WHITE)
                .with(FireworkEffect.Type.BALL_LARGE)
                .flicker(true)
                .trail(true)
                .build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
    }
}
