package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public final class PlaySoundAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "PLAY_SOUND";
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
            ActionHelper.playSoundAll(context, config.getString("sound_name", "entity.player.levelup"));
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
