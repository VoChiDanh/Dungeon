package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class ReachLocationAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "REACH_LOCATION";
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
            this.target = context.resolveLocation(config.getString("target", "0,64,0"));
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
