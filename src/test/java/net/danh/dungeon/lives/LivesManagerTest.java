package net.danh.dungeon.lives;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class LivesManagerTest {

    @Test
    void testPlayerLivesDataBounds() {
        UUID uuid = UUID.randomUUID();
        PlayerLivesData data = new PlayerLivesData(uuid, 3, 5, 1, 3600, System.currentTimeMillis());
        assertEquals(3, data.getLives());
        assertEquals(5, data.getMaxLives());

        data.setLives(10);
        assertEquals(5, data.getLives());

        data.setLives(-2);
        assertEquals(0, data.getLives());

        data.setLives(4);
        data.setMaxLives(2);
        assertEquals(2, data.getMaxLives());
        assertEquals(2, data.getLives());
    }
}
