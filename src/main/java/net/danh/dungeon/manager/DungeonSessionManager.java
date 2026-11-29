package net.danh.dungeon.manager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.condition.WaveConditionProvider;
import net.danh.dungeon.api.event.DungeonEndEvent;
import net.danh.dungeon.api.event.DungeonMobSpawnEvent;
import net.danh.dungeon.api.event.DungeonPlayerJoinEvent;
import net.danh.dungeon.api.event.DungeonPlayerLeaveEvent;
import net.danh.dungeon.api.event.DungeonRewardDistributeEvent;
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
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonGate;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonPlayer;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonState;
import net.danh.dungeon.model.DungeonWave;
import net.danh.dungeon.party.DungeonParty;
import net.danh.dungeon.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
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

        Optional<DungeonParty> partyOpt = plugin.getPartyManager().getPartyByPlayer(player.getUniqueId());
        if (partyOpt.isPresent()) {
            DungeonParty party = partyOpt.get();
            if (!party.isLeader(player.getUniqueId())) {
                plugin.getMessageManager().sendMessage(player, "dungeon.party-only-leader-can-join");
                return false;
            }

            if (party.getSize() > arena.getMaxPlayers()) {
                plugin.getMessageManager().sendMessage(player, "dungeon.party-too-large");
                return false;
            }

            List<Player> members = new ArrayList<>();
            for (UUID mUuid : party.getMemberUuids()) {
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
                case VICTORY -> endSession(session, DungeonState.VICTORY);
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
                startWave(session);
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

    public void handleMobDeath(@NotNull Entity entity) {
        for (DungeonSession session : activeSessions.values()) {
            if (session.removeAliveMob(entity.getUniqueId())) {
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

        plugin.getMessageManager().sendMessage(player, "dungeon.player-lost-life",
                Map.of("player", player.getName(), "lives", String.valueOf(dp.getCurrentLives())));

        if (dp.isEliminated()) {
            Location exitLoc = session.getArena().getExitLocation();
            if (exitLoc != null && exitLoc.getWorld() != null) {
                player.teleport(exitLoc);
            }
            player.hideBossBar(session.getBossBar());
        } else {
            DungeonInstanceEngine engine = getEngine(session.getArena().getInstanceMode());
            Location respawn = engine.getStartLocation(session);
            player.teleport(respawn);
        }

        if (session.getAlivePlayerCount() <= 0) {
            session.setState(DungeonState.DEFEAT);
        }
    }

    public void endSession(@NotNull DungeonSession session, @NotNull DungeonState state) {
        session.setState(state);
        DungeonEndEvent endEvent = new DungeonEndEvent(session, state);
        Bukkit.getPluginManager().callEvent(endEvent);

        if (state == DungeonState.VICTORY) {
            distributeRewards(session);
        } else if (state == DungeonState.DEFEAT) {
            for (UUID pId : session.getPlayerUuids()) {
                Player p = Bukkit.getPlayer(pId);
                if (p != null) {
                    SoundUtil.playSound(p, plugin.getConfigManager().getSoundDefeat());
                    plugin.getMessageManager().sendMessage(p, "dungeon.defeat");
                }
            }
        }

        // Cleanup entities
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
        engine.cleanupSession(session).thenRun(() -> {
            activeSessions.remove(session.getSessionId());
        });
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

        // Record victory in Leaderboard database
        plugin.getTopManager().recordVictory(session, clearTimeSeconds, rank);

        // Apply arena cooldowns to all players in the session
        for (UUID pId : session.getPlayerUuids()) {
            plugin.getCooldownManager().applyCooldown(pId, session.getArena());
        }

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
