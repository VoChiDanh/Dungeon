package net.danh.dungeon.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Optional;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.provider.action.ActionHelper;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.NotNull;

public final class DungeonGameListener implements Listener {

    private final Dungeon plugin;

    public DungeonGameListener(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(@NotNull EntityDeathEvent event) {
        Optional<DungeonSession> sessionOpt = plugin.getSessionManager().getSessionByMob(event.getEntity().getUniqueId());
        if (sessionOpt.isPresent()) {
            DungeonSession session = sessionOpt.get();
            if (session.getArena().getRules().clearMobDrops()) {
                event.getDrops().clear();
                event.setDroppedExp(0);
            }
        }
        plugin.getSessionManager().handleMobDeath(event.getEntity());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(@NotNull PlayerDeathEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null) {
            if (session.getArena().getRules().keepInventoryOnDeath()) {
                event.setKeepInventory(true);
                event.setKeepLevel(true);
                event.getDrops().clear();
                event.setDroppedExp(0);
            }
            plugin.getSessionManager().handlePlayerDeath(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDropItem(@NotNull PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null && session.getArena().getRules().preventItemDropping()) {
            event.setCancelled(true);
            plugin.getMessageManager().sendMessage(player, "dungeon.rule-drop-disabled");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTeleport(@NotNull PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            Player player = event.getPlayer();
            DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
            if (session != null && session.getArena().getRules().blockEnderPearls()) {
                event.setCancelled(true);
                plugin.getMessageManager().sendMessage(player, "dungeon.rule-enderpearl-disabled");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(@NotNull BlockBreakEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null) {
            if (!session.getArena().getRules().allowBlockBreak()) {
                event.setCancelled(true);
            }
            if (session.getArena().hasStages() && !session.getActiveStageActions().isEmpty()) {
                StageActionContext ctx = new StageActionContext(plugin, session);
                for (StageAction action : session.getActiveStageActions()) {
                    action.onBlockBreak(ctx, event);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(@NotNull PlayerInteractEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null && session.getArena().hasStages() && !session.getActiveStageActions().isEmpty()) {
            StageActionContext ctx = new StageActionContext(plugin, session);
            for (StageAction action : session.getActiveStageActions()) {
                action.onPlayerInteract(ctx, event);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteractEntity(@NotNull PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null && session.getArena().hasStages() && !session.getActiveStageActions().isEmpty()) {
            StageActionContext ctx = new StageActionContext(plugin, session);
            for (StageAction action : session.getActiveStageActions()) {
                action.onPlayerInteractEntity(ctx, event);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(@NotNull BlockPlaceEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session != null && !session.getArena().getRules().allowBlockPlace()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(@NotNull EntityDamageByEntityEvent event) {
        if (ActionHelper.isProtectedNpc(plugin, event.getEntity())) {
            if (event.getDamager() instanceof Player
                    || (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof Player)) {
                event.setCancelled(true);
                return;
            }
        }
        if (event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim) {
            DungeonSession session = plugin.getSessionManager().getSessionByPlayer(damager.getUniqueId()).orElse(null);
            if (session != null && session.hasPlayer(victim.getUniqueId())) {
                if (!session.getArena().getRules().allowPvP()) {
                    event.setCancelled(true);
                    return;
                }
                if (!plugin.getConfigManager().isPartyAllowFriendlyFire()
                        && plugin.getPartyProvider().areInSameParty(damager.getUniqueId(), victim.getUniqueId())) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommand(@NotNull PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("dungeon.admin")) {
            return;
        }
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(player.getUniqueId()).orElse(null);
        if (session == null) {
            return;
        }
        String rawMsg = event.getMessage().toLowerCase();
        String baseCmd = rawMsg.split(" ")[0];

        if (plugin.getConfigManager().isBlockTeleportCommands()
                && (baseCmd.equals("/tp") || baseCmd.equals("/warp") || baseCmd.equals("/spawn") || baseCmd.equals("/home"))) {
            event.setCancelled(true);
            plugin.getMessageManager().sendMessage(player, "dungeon.rule-command-blocked");
            return;
        }

        if (plugin.getConfigManager().isBlockCommands()) {
            for (String allowed : plugin.getConfigManager().getAllowedCommands()) {
                if (baseCmd.equalsIgnoreCase(allowed.trim())) {
                    return;
                }
            }
            event.setCancelled(true);
            plugin.getMessageManager().sendMessage(player, "dungeon.rule-command-blocked");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncChat(@NotNull AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getEditorManager().hasPendingInput(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        String plain = PlainTextComponentSerializer.plainText().serialize(event.message());
        Bukkit.getScheduler().runTask(plugin, () -> plugin.getEditorManager().handleChatInput(player, plain));
    }
}
