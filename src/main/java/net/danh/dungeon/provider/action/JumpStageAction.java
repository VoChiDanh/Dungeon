package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public final class JumpStageAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "JUMP_STAGE";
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
            int targetStage = config.getInt("target_stage", 1);
            context.jumpToStage(targetStage);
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
