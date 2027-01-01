package net.danh.dungeon.provider.action;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class BossBattleAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "BOSS_BATTLE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private volatile UUID bossUuid;
        private final AtomicBoolean spawnPending = new AtomicBoolean(false);
        private double maxHealth;
        private BossBar bossBar;
        private Map<Location, BlockData> sealedBlocks = new HashMap<>();
        private final Set<Integer> triggeredPhases = new HashSet<>();
        private int elapsedSeconds;
        private boolean enraged;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.sealedBlocks = ActionHelper.applySeal(context, config.getConfigurationSection("seal"));

            Location loc = context.resolveLocation(config.getString("location", "0,64,0"));
            if (loc == null) {
                ActionHelper.restoreBlocks(sealedBlocks);
                completed = true;
                return;
            }

            String mobType = config.getString("mob", "ZOMBIE");
            String customName = config.getString("custom_name", "<red><bold>Boss</bold></red>");
            BossBar.Color color = parseColor(config.getString("bar_color", "RED"));
            BossBar.Overlay overlay = parseOverlay(config.getString("bar_style", "SOLID"));
            this.bossBar = BossBar.bossBar(TextUtil.parse(customName), 1.0f, color, overlay);

            if (mobType.toUpperCase().startsWith("MYTHIC:")) {
                String[] parts = mobType.split(":");
                String mythicId = parts.length >= 2 ? parts[1].trim() : "";
                int level = parts.length >= 3 ? ActionHelper.parseAmount(parts[2]) : 1;
                spawnPending.set(true);
                ActionHelper.spawnMythicMob(context, loc, mythicId, level).whenComplete((opt, ex) -> {
                    Bukkit.getScheduler().runTask(context.getPlugin(), () -> {
                        if (opt != null && opt.isPresent() && opt.get() instanceof LivingEntity boss) {
                            initBossEntity(context, boss);
                        } else {
                            ActionHelper.restoreBlocks(sealedBlocks);
                            completed = true;
                        }
                        spawnPending.set(false);
                    });
                });
                return;
            }

            Entity ent = ActionHelper.spawnVanillaMob(context, loc, mobType, customName, false,
                    config.getStringList("attributes"), config.getStringList("equipment"));
            if (!(ent instanceof LivingEntity boss)) {
                ActionHelper.restoreBlocks(sealedBlocks);
                completed = true;
                return;
            }
            initBossEntity(context, boss);
        }

        private void initBossEntity(@NotNull StageActionContext context, @NotNull LivingEntity boss) {
            int players = Math.max(1, context.getOnlineAlivePlayers().size());
            double baseHp = config.getDouble("base_health", 200.0);
            double scalePerPlayer = config.getDouble("scale_health_per_player", 50.0);
            this.maxHealth = baseHp + Math.max(0, players - 1) * scalePerPlayer;

            Attribute maxHpAttr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
            if (maxHpAttr != null) {
                AttributeInstance inst = boss.getAttribute(maxHpAttr);
                if (inst != null) {
                    inst.setBaseValue(maxHealth);
                    boss.setHealth(maxHealth);
                }
            }
            this.bossUuid = boss.getUniqueId();

            for (Player p : context.getAllOnlinePlayers()) {
                p.showBossBar(bossBar);
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || spawnPending.get()) {
                return;
            }
            Entity ent = bossUuid != null ? Bukkit.getEntity(bossUuid) : null;
            if (!(ent instanceof LivingEntity boss) || boss.isDead() || !boss.isValid()) {
                finishBoss(context, ent != null ? ent.getLocation() : null);
                return;
            }

            elapsedSeconds++;
            double hp = boss.getHealth();
            float pct = (float) Math.max(0.0, Math.min(1.0, hp / maxHealth));
            bossBar.progress(pct);

            // Check HP% phases
            ConfigurationSection phases = config.getConfigurationSection("phases");
            if (phases != null) {
                int currentPct = (int) Math.round(pct * 100.0);
                for (String key : phases.getKeys(false)) {
                    int threshold;
                    try {
                        threshold = Integer.parseInt(key);
                    } catch (NumberFormatException ignored) {
                        continue;
                    }
                    if (currentPct <= threshold && triggeredPhases.add(threshold)) {
                        ConfigurationSection pSec = phases.getConfigurationSection(key);
                        if (pSec != null) {
                            String msg = pSec.getString("message", "");
                            if (!msg.isEmpty()) {
                                for (Player p : context.getAllOnlinePlayers()) {
                                    p.sendMessage(TextUtil.parse(msg));
                                }
                            }
                            ActionHelper.applyAttributes(boss, pSec.getStringList("attributes"));
                            ConfigurationSection reinf = pSec.getConfigurationSection("reinforcements");
                            if (reinf != null) {
                                int count = reinf.getInt("amount", 1);
                                String rMob = reinf.getString("mob", "ZOMBIE");
                                String rName = reinf.getString("custom_name");
                                for (int i = 0; i < count; i++) {
                                    ActionHelper.spawnMobOrMythic(context, boss.getLocation(), rMob, rName, false, List.of(), List.of());
                                }
                            }
                        }
                    }
                }
            }

            // Enrage check
            int enrageTime = config.getInt("enrage_time", -1);
            if (enrageTime > 0 && !enraged && elapsedSeconds >= enrageTime) {
                enraged = true;
                String enrageMsg = config.getString("enrage_message", "");
                if (!enrageMsg.isEmpty()) {
                    for (Player p : context.getAllOnlinePlayers()) {
                        p.sendMessage(TextUtil.parse(enrageMsg));
                    }
                }
                ActionHelper.applyAttributes(boss, config.getStringList("enrage_attributes"));
            }
        }

        private void finishBoss(@NotNull StageActionContext context, Location dropLoc) {
            if (dropLoc != null && dropLoc.getWorld() != null) {
                boolean holoDrops = context.getPlugin().getConfigManager().getRawConfig().getBoolean("hologram-drops.enabled", true);
                for (String dropStr : config.getStringList("custom_drops")) {
                    ItemStack item = ActionHelper.parseItemData(context.getPlugin(), dropStr);
                    if (item != null) {
                        Item dropped = dropLoc.getWorld().dropItemNaturally(dropLoc, item);
                        if (holoDrops) {
                            dropped.setCustomNameVisible(true);
                            if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                                dropped.customName(item.getItemMeta().displayName());
                            } else {
                                dropped.customName(TextUtil.parse("<yellow>" + item.getType().name() + " x" + item.getAmount() + "</yellow>"));
                            }
                        }
                    }
                }
            }
            cleanup(context);
            completed = true;
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            if (bossBar != null) {
                for (Player p : context.getAllOnlinePlayers()) {
                    p.hideBossBar(bossBar);
                }
            }
            ActionHelper.restoreBlocks(sealedBlocks);
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }

        private BossBar.Color parseColor(@NotNull String raw) {
            try {
                return BossBar.Color.valueOf(raw.toUpperCase());
            } catch (IllegalArgumentException ignored) {
                return BossBar.Color.RED;
            }
        }

        private BossBar.Overlay parseOverlay(@NotNull String raw) {
            try {
                return BossBar.Overlay.valueOf(raw.toUpperCase());
            } catch (IllegalArgumentException ignored) {
                return BossBar.Overlay.PROGRESS;
            }
        }
    }
}
