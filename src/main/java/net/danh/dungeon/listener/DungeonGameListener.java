package net.danh.dungeon.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Optional;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonSession;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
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
        if (session != null && !session.getArena().getRules().allowBlockBreak()) {
            event.setCancelled(true);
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
        if (event.getDamager() instanceof Player damager && event.getEntity() instanceof Player victim) {
            DungeonSession session = plugin.getSessionManager().getSessionByPlayer(damager.getUniqueId()).orElse(null);
            if (session != null && session.hasPlayer(victim.getUniqueId())) {
                if (!session.getArena().getRules().allowPvP()) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncChat(@NotNull AsyncChatEvent event) {
        Player player = event.getPlayer();
        String plain = PlainTextComponentSerializer.plainText().serialize(event.message());
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (plugin.getEditorManager().handleChatInput(player, plain)) {
                event.setCancelled(true);
            }
        });
    }
}
