package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class TeleportAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "TELEPORT";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            Location dest = context.resolveLocation(config.getString("location", "0,64,0"));
            String sound = config.getString("sound", "entity.enderman.teleport");
            if (dest != null && dest.getWorld() != null) {
                for (Player p : context.getAllOnlinePlayers()) {
                    p.teleport(dest);
                }
                ActionHelper.playSoundAll(context, sound);
            }
            completed = true;
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
