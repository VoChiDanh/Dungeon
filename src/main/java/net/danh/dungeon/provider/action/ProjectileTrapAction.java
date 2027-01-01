package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public final class ProjectileTrapAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "PROJECTILE_TRAP";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location origin;
        private Vector direction;
        private int durationSeconds;
        private int elapsedSeconds;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.origin = context.resolveLocation(config.getString("location", "0,64,0"));
            this.direction = parseVector(config.getString("direction", "0,-1,0"));
            this.durationSeconds = Math.max(1, config.getInt("duration", 200) / 20);
            if (origin == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || origin == null || origin.getWorld() == null) {
                return;
            }
            elapsedSeconds++;
            int intervalSec = Math.max(1, config.getInt("interval", 20) / 20);
            if (elapsedSeconds % intervalSec == 0) {
                double speed = config.getDouble("speed", 1.5);
                EntityType projType = EntityType.ARROW;
                try {
                    projType = EntityType.valueOf(config.getString("projectile_type", "ARROW").toUpperCase());
                } catch (IllegalArgumentException ignored) {
                }
                if (Projectile.class.isAssignableFrom(projType.getEntityClass() != null ? projType.getEntityClass() : Arrow.class)) {
                    Projectile proj = (Projectile) origin.getWorld().spawnEntity(origin, projType);
                    proj.setVelocity(direction.clone().normalize().multiply(speed));
                }
            }
            if (elapsedSeconds >= durationSeconds) {
                completed = true;
            }
        }

        private Vector parseVector(@NotNull String raw) {
            String[] parts = raw.split(",");
            if (parts.length < 3) {
                return new Vector(0, -1, 0);
            }
            try {
                return new Vector(Double.parseDouble(parts[0].trim()),
                        Double.parseDouble(parts[1].trim()),
                        Double.parseDouble(parts[2].trim()));
            } catch (NumberFormatException ignored) {
                return new Vector(0, -1, 0);
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
