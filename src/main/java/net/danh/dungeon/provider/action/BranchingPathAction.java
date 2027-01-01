package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class BranchingPathAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "BRANCHING_PATH";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location pathA;
        private Location pathB;
        private double radiusSq;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.pathA = context.resolveLocation(config.getString("path_a_loc", "0,64,0"));
            this.pathB = context.resolveLocation(config.getString("path_b_loc", "10,64,10"));
            double r = config.getDouble("radius", 3.0);
            this.radiusSq = r * r;
            if (pathA == null && pathB == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed) {
                return;
            }
            for (Player p : context.getOnlineAlivePlayers()) {
                if (pathA != null && p.getWorld().equals(pathA.getWorld()) && p.getLocation().distanceSquared(pathA) <= radiusSq) {
                    context.jumpToStage(config.getInt("stage_a", 2));
                    completed = true;
                    return;
                }
                if (pathB != null && p.getWorld().equals(pathB.getWorld()) && p.getLocation().distanceSquared(pathB) <= radiusSq) {
                    context.jumpToStage(config.getInt("stage_b", 3));
                    completed = true;
                    return;
                }
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
