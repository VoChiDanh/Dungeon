package net.danh.dungeon.provider.action;

import java.util.List;
import java.util.UUID;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public final class DefendCoreAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "DEFEND_CORE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private UUID coreUuid;
        private Location coreLoc;
        private int durationSeconds;
        private int elapsedSeconds;
        private boolean failed;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.coreLoc = context.resolveLocation(config.getString("location", "0,64,0"));
            this.durationSeconds = Math.max(1, config.getInt("duration", 600) / 20);
            if (coreLoc == null) {
                completed = true;
                return;
            }
            Entity ent = ActionHelper.spawnVanillaMob(context, coreLoc,
                    config.getString("core_type", "IRON_GOLEM"),
                    config.getString("core_name", "<aqua><bold>Sacred Core</bold></aqua>"),
                    false, List.of(), List.of());
            if (ent instanceof LivingEntity core) {
                context.getSession().removeAliveMob(core.getUniqueId());
                ActionHelper.markProtectedNpc(context.getPlugin(), core);
                core.setAI(false);
                double hp = config.getDouble("core_health", 500.0);
                Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
                if (attr != null) {
                    AttributeInstance inst = core.getAttribute(attr);
                    if (inst != null) {
                        inst.setBaseValue(hp);
                        core.setHealth(hp);
                    }
                }
                this.coreUuid = core.getUniqueId();
            } else {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || failed || coreLoc == null) {
                return;
            }
            Entity core = coreUuid != null ? Bukkit.getEntity(coreUuid) : null;
            if (core == null || core.isDead() || !core.isValid()) {
                failed = true;
                return;
            }
            elapsedSeconds++;
            int intervalSec = Math.max(1, config.getInt("attacker_interval", 100) / 20);
            if (elapsedSeconds % intervalSec == 0) {
                int amount = config.getInt("attacker_amount", 3);
                String mob = config.getString("attacker_mob", "ZOMBIE");
                String name = config.getString("attacker_name", "<red>Invader</red>");
                boolean baby = config.getBoolean("attacker_is_baby", false);
                List<String> attrs = config.getStringList("attacker_attributes");
                List<String> eq = config.getStringList("attacker_equipment");
                for (int i = 0; i < amount; i++) {
                    Location spawnLoc = coreLoc.clone().add((i % 2 == 0 ? 5 : -5), 0, (i % 3 == 0 ? 5 : -5));
                    ActionHelper.spawnMobOrMythic(context, spawnLoc, mob, name, baby, attrs, eq);
                }
            }
            if (elapsedSeconds >= durationSeconds) {
                cleanup(context);
                completed = true;
            }
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            Entity core = coreUuid != null ? Bukkit.getEntity(coreUuid) : null;
            if (core != null) {
                core.remove();
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }

        @Override
        public boolean isFailed() {
            return failed;
        }
    }
}
