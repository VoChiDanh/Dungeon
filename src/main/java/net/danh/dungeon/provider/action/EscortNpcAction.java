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
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

public final class EscortNpcAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "ESCORT_NPC";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private UUID vipUuid;
        private Location targetLoc;
        private double successRadiusSq;
        private int elapsedSeconds;
        private boolean failed;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            Location startLoc = context.resolveLocation(config.getString("start_location", "0,64,0"));
            this.targetLoc = context.resolveLocation(config.getString("target_location", "20,64,20"));
            double r = config.getDouble("success_radius", 4.0);
            this.successRadiusSq = r * r;
            if (startLoc == null || targetLoc == null) {
                completed = true;
                return;
            }
            Entity ent = ActionHelper.spawnVanillaMob(context, startLoc,
                    config.getString("entity_type", "VILLAGER"),
                    config.getString("custom_name", "<green>VIP Escort</green>"),
                    config.getBoolean("vip_is_baby", false),
                    config.getStringList("vip_attributes"),
                    config.getStringList("vip_equipment"));
            if (ent instanceof Mob vip) {
                context.getSession().removeAliveMob(vip.getUniqueId());
                ActionHelper.markProtectedNpc(context.getPlugin(), vip);
                double maxHp = config.getDouble("max_health", 100.0);
                Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
                if (attr != null) {
                    AttributeInstance inst = vip.getAttribute(attr);
                    if (inst != null) {
                        inst.setBaseValue(maxHp);
                        vip.setHealth(maxHp);
                    }
                }
                this.vipUuid = vip.getUniqueId();
            } else {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || failed || targetLoc == null) {
                return;
            }
            Entity ent = vipUuid != null ? Bukkit.getEntity(vipUuid) : null;
            if (!(ent instanceof Mob vip) || vip.isDead() || !vip.isValid()) {
                failed = true;
                return;
            }
            elapsedSeconds++;
            double speed = config.getDouble("speed", 1.0);
            vip.getPathfinder().moveTo(targetLoc, speed);

            if (vip.getWorld().equals(targetLoc.getWorld())
                    && vip.getLocation().distanceSquared(targetLoc) <= successRadiusSq) {
                cleanup(context);
                completed = true;
                return;
            }

            int intervalSec = Math.max(1, config.getInt("attacker_interval", 100) / 20);
            if (elapsedSeconds % intervalSec == 0) {
                int amount = config.getInt("attacker_amount", 2);
                String mob = config.getString("attacker_mob", "ZOMBIE");
                String name = config.getString("attacker_name", "<red>Assassin</red>");
                boolean baby = config.getBoolean("attacker_is_baby", false);
                List<String> attrs = config.getStringList("attacker_attributes");
                List<String> eq = config.getStringList("attacker_equipment");
                for (int i = 0; i < amount; i++) {
                    Location spawnLoc = vip.getLocation().clone().add((i % 2 == 0 ? 4 : -4), 0, 4);
                    ActionHelper.spawnMobOrMythic(context, spawnLoc, mob, name, baby, attrs, eq);
                }
            }
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            Entity ent = vipUuid != null ? Bukkit.getEntity(vipUuid) : null;
            if (ent != null) {
                ent.remove();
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
