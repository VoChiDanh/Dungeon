package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class CheckpointAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "CHECKPOINT";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location target;
        private double radiusSq;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.target = context.resolveLocation(config.getString("location", "0,64,0"));
            double radius = config.getDouble("radius", 3.0);
            this.radiusSq = radius * radius;
            if (target == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || target == null) {
                return;
            }
            for (Player p : context.getOnlineAlivePlayers()) {
                if (p.getWorld().equals(target.getWorld()) && p.getLocation().distanceSquared(target) <= radiusSq) {
                    context.setCheckpoint(target);
                    ActionHelper.playSoundAll(context, config.getString("sound", "entity.player.levelup"));
                    try {
                        Particle particle = Particle.valueOf(config.getString("particle", "TOTEM_OF_UNDYING").toUpperCase());
                        target.getWorld().spawnParticle(particle, target.clone().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.05);
                    } catch (IllegalArgumentException ignored) {
                    }
                    completed = true;
                    break;
                }
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
