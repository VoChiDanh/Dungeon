package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class DamageZoneAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "DAMAGE_ZONE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location center;
        private double radiusSq;
        private double damage;
        private int durationSeconds;
        private int elapsedSeconds;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.center = context.resolveLocation(config.getString("location",
                    config.getString("center", "0,64,0")));
            double r = config.getDouble("radius", 5.0);
            this.radiusSq = r * r;
            this.damage = config.getDouble("damage", 4.0);
            this.durationSeconds = Math.max(1, config.getInt("duration", 200) / 20);
            if (center == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || center == null || center.getWorld() == null) {
                return;
            }
            elapsedSeconds++;
            try {
                Particle p = Particle.valueOf(config.getString("particle", "CAMPFIRE_COSY_SMOKE").toUpperCase());
                center.getWorld().spawnParticle(p, center, 10, 1.5, 0.2, 1.5, 0.01);
            } catch (IllegalArgumentException ignored) {
            }

            int intervalSec = Math.max(1, config.getInt("interval", 20) / 20);
            if (elapsedSeconds % intervalSec == 0) {
                for (Player player : context.getOnlineAlivePlayers()) {
                    if (player.getWorld().equals(center.getWorld())
                            && player.getLocation().distanceSquared(center) <= radiusSq) {
                        player.damage(damage);
                    }
                }
            }

            if (elapsedSeconds >= durationSeconds) {
                completed = true;
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
