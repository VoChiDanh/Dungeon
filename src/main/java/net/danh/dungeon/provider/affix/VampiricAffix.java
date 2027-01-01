package net.danh.dungeon.provider.affix;

import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.affix.AffixProvider;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class VampiricAffix implements AffixProvider {

    private final Dungeon plugin;

    public VampiricAffix(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "VAMPIRIC";
    }

    @Override
    public void onMobDamagePlayer(@NotNull DungeonSession session, @NotNull LivingEntity mob, @NotNull Player victim, double damage) {
        double pct = plugin.getConfigManager().getRawConfig().getDouble("affixes-settings.vampiric.heal-percentage", 0.5);
        double heal = damage * pct;
        if (heal <= 0 || mob.isDead()) {
            return;
        }
        Attribute maxHpAttr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
        double maxHp = 20.0;
        if (maxHpAttr != null) {
            AttributeInstance inst = mob.getAttribute(maxHpAttr);
            if (inst != null) {
                maxHp = inst.getValue();
            }
        }
        mob.setHealth(Math.min(maxHp, mob.getHealth() + heal));
        mob.getWorld().spawnParticle(Particle.HEART, mob.getLocation().add(0, 1.5, 0), 5, 0.3, 0.3, 0.3, 0.01);
    }
}
