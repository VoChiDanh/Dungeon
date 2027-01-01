package net.danh.dungeon.provider.action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class MythicWaveAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "MYTHIC_WAVE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private final List<UUID> spawnedMobs = new CopyOnWriteArrayList<>();
        private final AtomicInteger pendingSpawns = new AtomicInteger(0);
        private Map<Location, BlockData> sealedBlocks = new HashMap<>();
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.sealedBlocks = ActionHelper.applySeal(context, config.getConfigurationSection("seal"));

            String mythicId = config.getString("mob", "");
            int level = config.getInt("level", 1);
            int baseAmount = config.getInt("amount", 1);
            boolean scale = config.getBoolean("scale_with_party", false);
            int total = ActionHelper.computeScaledAmount(context, baseAmount, scale);

            List<String> rawLocs = config.getStringList("locations");
            if (rawLocs.isEmpty() || mythicId.isEmpty()) {
                ActionHelper.restoreBlocks(sealedBlocks);
                completed = true;
                return;
            }
            for (int i = 0; i < total; i++) {
                Location loc = context.resolveLocation(rawLocs.get(i % rawLocs.size()));
                if (loc != null) {
                    pendingSpawns.incrementAndGet();
                    ActionHelper.spawnMythicMob(context, loc, mythicId, level).whenComplete((opt, ex) -> {
                        if (opt != null && opt.isPresent()) {
                            spawnedMobs.add(opt.get().getUniqueId());
                        }
                        pendingSpawns.decrementAndGet();
                    });
                }
            }
            if (context.getPlugin().getMobProviderRegistry().getProvider("MYTHICMOBS").isEmpty()
                    && context.getPlugin().getMobProviderRegistry().getProvider("MYTHIC").isEmpty()) {
                ActionHelper.restoreBlocks(sealedBlocks);
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (!completed && pendingSpawns.get() <= 0 && ActionHelper.allTrackedMobsDead(spawnedMobs, context)) {
                ActionHelper.restoreBlocks(sealedBlocks);
                completed = true;
            }
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            ActionHelper.restoreBlocks(sealedBlocks);
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
