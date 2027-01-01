package net.danh.dungeon.provider.action;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class RandomWaveAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "RANDOM_WAVE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private record WeightedEntry(@NotNull String kind, @NotNull String id, int weight, int level) {
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private final List<UUID> spawnedMobs = new CopyOnWriteArrayList<>();
        private final AtomicInteger pendingSpawns = new AtomicInteger(0);
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            List<WeightedEntry> entries = new ArrayList<>();
            int totalWeight = 0;

            for (String raw : config.getStringList("random_mobs")) {
                String[] parts = raw.split(":");
                if (parts.length < 3) {
                    continue;
                }
                String kind = parts[0].trim().toUpperCase();
                String id = parts[1].trim();
                int weight = ActionHelper.parseAmount(parts[2]);
                int level = parts.length >= 4 ? ActionHelper.parseAmount(parts[3]) : 1;
                entries.add(new WeightedEntry(kind, id, weight, level));
                totalWeight += weight;
            }

            List<String> rawLocs = config.getStringList("locations");
            if (entries.isEmpty() || totalWeight <= 0 || rawLocs.isEmpty()) {
                completed = true;
                return;
            }

            int total = ActionHelper.computeScaledAmount(context, config.getInt("amount", 1),
                    config.getBoolean("scale_with_party", false));

            for (int i = 0; i < total; i++) {
                WeightedEntry chosen = pickWeighted(entries, totalWeight);
                Location loc = context.resolveLocation(rawLocs.get(i % rawLocs.size()));
                if (loc == null || chosen == null) {
                    continue;
                }
                if ("MYTHIC".equals(chosen.kind())) {
                    pendingSpawns.incrementAndGet();
                    ActionHelper.spawnMythicMob(context, loc, chosen.id(), chosen.level()).whenComplete((opt, ex) -> {
                        if (opt != null && opt.isPresent()) {
                            spawnedMobs.add(opt.get().getUniqueId());
                        }
                        pendingSpawns.decrementAndGet();
                    });
                } else {
                    Entity ent = ActionHelper.spawnVanillaMob(context, loc, chosen.id(), null, false, List.of(), List.of());
                    if (ent != null) {
                        spawnedMobs.add(ent.getUniqueId());
                    }
                }
            }
        }

        private WeightedEntry pickWeighted(@NotNull List<WeightedEntry> entries, int totalWeight) {
            int roll = ThreadLocalRandom.current().nextInt(totalWeight);
            int acc = 0;
            for (WeightedEntry e : entries) {
                acc += e.weight();
                if (roll < acc) {
                    return e;
                }
            }
            return entries.get(0);
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (!completed && pendingSpawns.get() <= 0 && ActionHelper.allTrackedMobsDead(spawnedMobs, context)) {
                completed = true;
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
