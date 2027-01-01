package net.danh.dungeon.provider.action;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class SpawnWaveAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "SPAWN_WAVE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private final List<UUID> spawnedMobs = new ArrayList<>();
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            String mobType = config.getString("mob", "ZOMBIE");
            int baseAmount = config.getInt("amount", 1);
            boolean scale = config.getBoolean("scale_with_party", false);
            int total = ActionHelper.computeScaledAmount(context, baseAmount, scale);
            String customName = config.getString("custom_name");
            boolean isBaby = config.getBoolean("is_baby", false);
            List<String> attributes = config.getStringList("attributes");
            List<String> equipment = config.getStringList("equipment");

            List<String> rawLocs = config.getStringList("locations");
            if (rawLocs.isEmpty()) {
                completed = true;
                return;
            }
            for (int i = 0; i < total; i++) {
                Location loc = context.resolveLocation(rawLocs.get(i % rawLocs.size()));
                if (loc != null) {
                    Entity ent = ActionHelper.spawnVanillaMob(context, loc, mobType, customName, isBaby, attributes, equipment);
                    if (ent != null) {
                        spawnedMobs.add(ent.getUniqueId());
                    }
                }
            }
            if (spawnedMobs.isEmpty()) {
                completed = true;
            }
        }

        @Override
        public void onMobDeath(@NotNull StageActionContext context, @NotNull Entity entity) {
            if (!spawnedMobs.contains(entity.getUniqueId())) {
                return;
            }
            Location loc = entity.getLocation();
            if (loc.getWorld() == null) {
                return;
            }
            for (String dropEntry : config.getStringList("custom_drops")) {
                String[] parts = dropEntry.split(":");
                if (parts.length >= 3) {
                    try {
                        double chance = Double.parseDouble(parts[2].trim());
                        if (ThreadLocalRandom.current().nextDouble(100.0) > chance) {
                            continue;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
                ItemStack item = ActionHelper.parseItemData(context.getPlugin(), dropEntry);
                if (item != null) {
                    loc.getWorld().dropItemNaturally(loc, item);
                }
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (!completed && ActionHelper.allTrackedMobsDead(spawnedMobs, context)) {
                completed = true;
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
