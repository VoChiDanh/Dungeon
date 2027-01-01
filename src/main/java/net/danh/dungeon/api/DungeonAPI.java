package net.danh.dungeon.api;

import java.util.Optional;
import java.util.UUID;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.action.StageActionRegistry;
import net.danh.dungeon.api.affix.AffixRegistry;
import net.danh.dungeon.api.condition.WaveConditionRegistry;
import net.danh.dungeon.api.item.ItemProviderRegistry;
import net.danh.dungeon.api.mob.MobProviderRegistry;
import net.danh.dungeon.api.party.PartyProvider;
import net.danh.dungeon.api.requirement.RequirementRegistry;
import net.danh.dungeon.api.reward.RewardProviderRegistry;
import net.danh.dungeon.constant.PluginConstants;
import net.danh.dungeon.cooldown.CooldownManager;
import net.danh.dungeon.database.TopManager;
import net.danh.dungeon.hologram.HologramManager;
import net.danh.dungeon.lives.LivesManager;
import net.danh.dungeon.manager.ArenaManager;
import net.danh.dungeon.manager.DungeonSessionManager;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonState;
import net.danh.dungeon.party.PartyManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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
    public static StageActionRegistry getStageActionRegistry() {
        ensureInitialized();
        return plugin.getStageActionRegistry();
    }

    @NotNull
    public static AffixRegistry getAffixRegistry() {
        ensureInitialized();
        return plugin.getAffixRegistry();
    }

    @NotNull
    public static Optional<DungeonSession> getPlayerSession(@NotNull UUID playerUuid) {
        ensureInitialized();
        return plugin.getSessionManager().getSessionByPlayer(playerUuid);
    }

    @NotNull
    public static PartyProvider getPartyProvider() {
        ensureInitialized();
        return plugin.getPartyProvider();
    }

    public static void setPartyProvider(@NotNull PartyProvider partyProvider) {
        ensureInitialized();
        plugin.setPartyProvider(partyProvider);
    }

    @NotNull
    public static ItemProviderRegistry getItemProviderRegistry() {
        ensureInitialized();
        return plugin.getItemProviderRegistry();
    }

    @NotNull
    public static LivesManager getLivesManager() {
        ensureInitialized();
        return plugin.getLivesManager();
    }

    @NotNull
    public static TopManager getTopManager() {
        ensureInitialized();
        return plugin.getTopManager();
    }

    @NotNull
    public static CooldownManager getCooldownManager() {
        ensureInitialized();
        return plugin.getCooldownManager();
    }

    @NotNull
    public static HologramManager getHologramManager() {
        ensureInitialized();
        return plugin.getHologramManager();
    }

    @NotNull
    public static PartyManager getPartyManager() {
        ensureInitialized();
        return plugin.getPartyManager();
    }

    public static boolean joinDungeon(@NotNull Player player, @NotNull String arenaId) {
        return joinDungeon(player, arenaId, player.hasPermission(PluginConstants.PERMISSION_ADMIN));
    }

    public static boolean joinDungeon(@NotNull Player player, @NotNull String arenaId, boolean allowPrivate) {
        ensureInitialized();
        DungeonArena arena = plugin.getArenaManager().getArena(arenaId.toLowerCase()).orElse(null);
        if (arena == null) {
            return false;
        }
        if (!arena.isPublicArena() && !allowPrivate) {
            return false;
        }
        return plugin.getSessionManager().joinSession(player, arena);
    }

    public static void quitDungeon(@NotNull Player player) {
        ensureInitialized();
        plugin.getSessionManager().leaveSession(player);
    }

    public static void forceStopDungeon(@NotNull UUID playerUuid) {
        ensureInitialized();
        plugin.getSessionManager().getSessionByPlayer(playerUuid).ifPresent(session ->
                plugin.getSessionManager().endSession(session, DungeonState.CLEANUP));
    }

    public static boolean isPlaying(@NotNull Player player) {
        return isPlaying(player.getUniqueId());
    }

    public static boolean isPlaying(@NotNull UUID playerUuid) {
        ensureInitialized();
        return plugin.getSessionManager().getSessionByPlayer(playerUuid).isPresent();
    }

    public static void giveItemSafely(@NotNull Player player, @NotNull ItemStack item) {
        player.getInventory().addItem(item).values()
                .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    @NotNull
    public static String getPluginVersion() {
        ensureInitialized();
        return plugin.getPluginMeta().getVersion();
    }
}
