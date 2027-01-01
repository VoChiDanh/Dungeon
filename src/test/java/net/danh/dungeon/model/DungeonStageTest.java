package net.danh.dungeon.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class DungeonStageTest {

    @Test
    void testStageAndWaveParsing() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("display-name", "<red>Test</red>");
        cfg.set("stages.1.chance", 100.0);
        cfg.set("stages.1.actions.arrival.type", "REACH_LOCATION");
        cfg.set("stages.1.actions.arrival.target", "10,64,10");
        cfg.set("stages.2.chance", 50.0);
        cfg.set("stages.2.actions.boss.type", "BOSS_BATTLE");

        DungeonArena arena = DungeonArena.fromConfiguration("test_stage", cfg);
        assertTrue(arena.hasStages());
        assertEquals(2, arena.getStages().size());
        assertEquals("REACH_LOCATION", arena.getStages().get(0).getActions().get(0).type());
        assertEquals(50.0, arena.getStages().get(1).getChance());
        assertFalse(arena.getWaves().size() > 0);

        YamlConfiguration saved = new YamlConfiguration();
        arena.saveToConfiguration(saved);
        DungeonArena reloaded = DungeonArena.fromConfiguration("test_stage", saved);
        assertTrue(reloaded.hasStages());
        assertEquals(2, reloaded.getStages().size());
        assertEquals("REACH_LOCATION", reloaded.getStages().get(0).getActions().get(0).type());
    }
}
