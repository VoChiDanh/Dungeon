package net.danh.dungeon.provider.action;

import java.util.List;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class ControlZoneAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "CONTROL_ZONE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location center;
        private double startRadius;
        private double endRadius;
        private int requiredSeconds;
        private int heldSeconds;
        private int tickCount;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.center = context.resolveLocation(config.getString("center", "0,64,0"));
            this.startRadius = config.getDouble("start_radius", 10.0);
            this.endRadius = config.getDouble("end_radius", 3.0);
            this.requiredSeconds = Math.max(1, config.getInt("required_time", 20));
            if (center == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || center == null || center.getWorld() == null) {
                return;
            }
            tickCount++;
            double ratio = Math.min(1.0, (double) heldSeconds / requiredSeconds);
            double currentRadius = startRadius - (startRadius - endRadius) * ratio;
            double radiusSq = currentRadius * currentRadius;

            boolean someoneInside = false;
            for (Player p : context.getOnlineAlivePlayers()) {
                if (p.getWorld().equals(center.getWorld()) && p.getLocation().distanceSquared(center) <= radiusSq) {
                    someoneInside = true;
                    break;
                }
            }
            if (someoneInside) {
                heldSeconds++;
                if (heldSeconds >= requiredSeconds) {
                    completed = true;
                    return;
                }
            }

            // Spawn zone ring particles
            for (int i = 0; i < 16; i++) {
                double angle = (2.0 * Math.PI * i) / 16.0;
                Location pLoc = center.clone().add(Math.cos(angle) * currentRadius, 0.2, Math.sin(angle) * currentRadius);
                center.getWorld().spawnParticle(Particle.END_ROD, pLoc, 1, 0, 0, 0, 0);
            }

            int mobIntervalSec = Math.max(1, config.getInt("mob_interval", 60) / 20);
            String mobType = config.getString("mob", "");
            if (!mobType.isEmpty() && tickCount % mobIntervalSec == 0) {
                ActionHelper.spawnMobOrMythic(context, center, mobType, config.getString("custom_name"),
                        false, List.of(), List.of());
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
