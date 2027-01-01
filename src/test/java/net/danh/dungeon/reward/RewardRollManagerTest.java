package net.danh.dungeon.reward;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class RewardRollManagerTest {

    @Test
    void testSoloAndPartyTierResolution() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("solo-tiers.300", 3);
        cfg.set("solo-tiers.600", 2);
        cfg.set("solo-tiers.1200", 1);
        cfg.set("party-tiers.240", 3);
        cfg.set("party-tiers.500", 2);
        cfg.set("party-tiers.1000", 1);
        cfg.set("pool.r1.type", "ITEM");
        cfg.set("pool.r1.value", "DIAMOND:1-3");
        cfg.set("pool.r1.chance", 50.0);

        RewardRollManager mgr = new RewardRollManager(null);
        assertEquals(3, mgr.resolveTierRolls(cfg, false, 250));
        assertEquals(2, mgr.resolveTierRolls(cfg, false, 450));
        assertEquals(1, mgr.resolveTierRolls(cfg, false, 1500));

        assertEquals(3, mgr.resolveTierRolls(cfg, true, 200));
        assertEquals(2, mgr.resolveTierRolls(cfg, true, 300));

        List<RewardRollManager.PoolEntry> pool = mgr.loadPool(cfg);
        assertEquals(1, pool.size());
        assertNotNull(mgr.rollWeighted(pool));
    }
}
