package net.danh.dungeon.provider.affix;

import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.affix.AffixProvider;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class VolcanicAffix implements AffixProvider {

    private final Dungeon plugin;

    public VolcanicAffix(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "VOLCANIC";
    }

    @Override
    public void onMobDamagePlayer(@NotNull DungeonSession session, @NotNull LivingEntity mob, @NotNull Player victim, double damage) {
        double chance = plugin.getConfigManager().getRawConfig().getDouble("affixes-settings.volcanic.chance", 0.25);
        if (ThreadLocalRandom.current().nextDouble() > chance) {
            return;
        }
        Location targetLoc = victim.getLocation().clone();
        long delayTicks = Math.max(10L, plugin.getConfigManager().getRawConfig().getLong("affixes-settings.volcanic.delay-ticks", 40L));
        double radius = plugin.getConfigManager().getRawConfig().getDouble("affixes-settings.volcanic.radius", 3.0);
        double explosionDamage = plugin.getConfigManager().getRawConfig().getDouble("affixes-settings.volcanic.damage", 10.0);

        if (targetLoc.getWorld() != null) {
            targetLoc.getWorld().spawnParticle(Particle.FLAME, targetLoc, 15, 0.5, 0.1, 0.5, 0.02);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (targetLoc.getWorld() == null) {
                return;
            }
            targetLoc.getWorld().spawnParticle(Particle.EXPLOSION, targetLoc, 1);
            double radiusSq = radius * radius;
            for (Player p : targetLoc.getWorld().getPlayers()) {
                if (session.hasPlayer(p.getUniqueId()) && p.getLocation().distanceSquared(targetLoc) <= radiusSq) {
                    p.damage(explosionDamage);
                }
            }
        }, delayTicks);
    }
}
