package net.danh.dungeon.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testTopStatsAndCooldownCrud() {
        File dbFile = tempDir.resolve("test_dungeon.db").toFile();
        DatabaseManager db = new DatabaseManager(null, dbFile);
        db.initSyncForTest();

        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();

        // Record records for solo & party
        db.saveRecord(new TopRecord(0, "crypt", 120, "Alice", 1, "A", System.currentTimeMillis())).join();
        db.saveRecord(new TopRecord(0, "crypt", 95, "Alice, Bob", 2, "S", System.currentTimeMillis())).join();

        List<TopRecord> allTop = db.getTopRecords("crypt", 10).join();
        assertEquals(2, allTop.size());
        assertEquals(95, allTop.get(0).clearTimeSeconds());

        List<TopRecord> partyTop = db.getTopPartyRecords("crypt", 10).join();
        assertEquals(1, partyTop.size());
        assertEquals("Alice, Bob", partyTop.get(0).playerNames());

        // First clear & stats
        boolean firstClear = db.recordPlayerVictoryStats("crypt", player1, "Alice", 15).join();
        assertTrue(firstClear);
        boolean secondClear = db.recordPlayerVictoryStats("crypt", player1, "Alice", 10).join();
        assertFalse(secondClear);

        db.recordPlayerVictoryStats("crypt", player2, "Bob", 30).join();

        List<TopStatRecord> topKills = db.getTopStatRecords("crypt", true, 10).join();
        assertEquals(2, topKills.size());
        assertEquals("Bob", topKills.get(0).playerName());
        assertEquals(30, topKills.get(0).value());

        List<TopStatRecord> topClears = db.getTopStatRecords("crypt", false, 10).join();
        assertEquals(2, topClears.size());
        assertEquals("Alice", topClears.get(0).playerName());
        assertEquals(2, topClears.get(0).value());

        // Cooldowns
        long future = System.currentTimeMillis() + 60_000L;
        db.savePlayerCooldown(player1, "crypt", future).join();
        Map<String, Long> cooldowns = db.loadPlayerCooldowns(player1).join();
        assertTrue(cooldowns.containsKey("crypt"));

        db.savePlayerCooldown(player1, "crypt", 0L).join();
        assertTrue(db.loadPlayerCooldowns(player1).join().isEmpty());

        // Reset
        db.resetPlayerTop(player1, "crypt").join();
        assertEquals(1, db.getTopStatRecords("crypt", false, 10).join().size());

        db.resetArenaTop("crypt").join();
        assertTrue(db.getTopRecords("crypt", 10).join().isEmpty());
        assertTrue(db.getTopStatRecords("crypt", true, 10).join().isEmpty());

        db.close();
    }
}
