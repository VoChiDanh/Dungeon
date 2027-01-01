package net.danh.dungeon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class SinceDungeonImporterTest {

    @Test
    void testImportedArenaCompatibility() {
        YamlConfiguration arenaCfg = new YamlConfiguration();
        arenaCfg.set("id", "crypt");
        arenaCfg.set("instance-mode", "WORLD_BASED");
        arenaCfg.set("world-template", "ForgottenCrypt_Template");
        arenaCfg.set("public", false);
        arenaCfg.set("settings.max-players", 6);
        arenaCfg.set("settings.required-lives-to-join", 2);
        arenaCfg.set("settings.out-of-lives-action", "SPECTATE");
        arenaCfg.set("stages.1.chance", 100.0);
        arenaCfg.set("stages.1.actions.arrival.type", "REACH_LOCATION");

        DungeonArena arena = DungeonArena.fromConfiguration("crypt", arenaCfg);
        assertEquals(DungeonInstanceMode.WORLD_BASED, arena.getInstanceMode());
        assertEquals("ForgottenCrypt_Template", arena.getWorldTemplate());
        assertEquals(6, arena.getMaxPlayers());
        assertEquals(2, arena.getRequiredLivesToJoin());
        assertEquals("SPECTATE", arena.getOutOfLivesAction());
        assertTrue(arena.hasStages());
    }
}
