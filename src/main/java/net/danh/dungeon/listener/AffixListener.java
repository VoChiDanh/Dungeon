package net.danh.dungeon.listener;

import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.affix.AffixProvider;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;

public final class AffixListener implements Listener {

    private final Dungeon plugin;

    public AffixListener(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobDamagePlayer(@NotNull EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim) || !(event.getDamager() instanceof LivingEntity mob)) {
            return;
        }
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(victim.getUniqueId()).orElse(null);
        if (session == null || !session.getAliveMobUuids().contains(mob.getUniqueId())) {
            return;
        }
        for (String affixId : session.getArena().getAffixes()) {
            AffixProvider provider = plugin.getAffixRegistry().getProvider(affixId).orElse(null);
            if (provider != null) {
                provider.onMobDamagePlayer(session, mob, victim, event.getFinalDamage());
            }
        }
    }
}
