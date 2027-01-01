package net.danh.dungeon.provider.action;

import java.time.Duration;
import java.util.List;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class CinematicDialogueAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "CINEMATIC_DIALOGUE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private List<String> frames;
        private int frameIndex;
        private int waitSeconds;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.frames = config.getStringList("frames");
            if (frames.isEmpty()) {
                completed = true;
            } else {
                playCurrentFrame(context);
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed) {
                return;
            }
            if (waitSeconds > 0) {
                waitSeconds--;
                return;
            }
            frameIndex++;
            if (frameIndex >= frames.size()) {
                completed = true;
            } else {
                playCurrentFrame(context);
            }
        }

        private void playCurrentFrame(@NotNull StageActionContext context) {
            // Format: <ticks>;<title>;<subtitle>;<chat message>;<sound>
            String raw = frames.get(frameIndex);
            String[] parts = raw.split(";", 5);
            int ticks = 40;
            try {
                ticks = Math.max(20, Integer.parseInt(parts[0].trim()));
            } catch (NumberFormatException ignored) {
            }
            this.waitSeconds = Math.max(1, ticks / 20);
            String titleStr = parts.length > 1 ? parts[1] : "";
            String subStr = parts.length > 2 ? parts[2] : "";
            String chatStr = parts.length > 3 ? parts[3] : "";
            String soundStr = parts.length > 4 ? parts[4] : "";

            Title title = Title.title(
                    TextUtil.parse(titleStr),
                    TextUtil.parse(subStr),
                    Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(waitSeconds), Duration.ofMillis(250))
            );
            for (Player p : context.getAllOnlinePlayers()) {
                if (!titleStr.isEmpty() || !subStr.isEmpty()) {
                    p.showTitle(title);
                }
                if (!chatStr.isEmpty()) {
                    p.sendMessage(TextUtil.parse(chatStr));
                }
            }
            ActionHelper.playSoundAll(context, soundStr);
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
