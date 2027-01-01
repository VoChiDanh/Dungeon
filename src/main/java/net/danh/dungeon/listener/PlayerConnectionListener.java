package net.danh.dungeon.listener;

import net.danh.dungeon.Dungeon;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public final class PlayerConnectionListener implements Listener {

    private final Dungeon plugin;

    public PlayerConnectionListener(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(@NotNull PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getLivesManager().loadPlayer(player.getUniqueId());
        plugin.getCooldownManager().loadForPlayer(player.getUniqueId());
        if (plugin.getSnapshotManager().hasSnapshot(player.getUniqueId())) {
            if (plugin.getSnapshotManager().restoreSnapshot(player)) {
                plugin.getMessageManager().sendMessage(player, "dungeon.snapshot-restored");
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(@NotNull PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getSessionManager().leaveSession(player);
        plugin.getPartyManager().handlePlayerQuit(player);
        plugin.getEditorManager().removeEditingArena(player.getUniqueId());
        plugin.getEditorManager().clearPendingInput(player.getUniqueId());
        plugin.getLivesManager().unloadPlayer(player.getUniqueId());
        plugin.getCooldownManager().unloadPlayer(player.getUniqueId());
    }
}
