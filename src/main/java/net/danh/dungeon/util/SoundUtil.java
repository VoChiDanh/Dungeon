package net.danh.dungeon.util;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SoundUtil {

    private SoundUtil() {
        // Utility class
    }

    public static void playSound(@NotNull Player player, @Nullable String soundKey) {
        playSound(player, soundKey, 1.0f, 1.0f);
    }

    public static void playSound(@NotNull Player player, @Nullable String soundKey, float volume, float pitch) {
        if (soundKey == null || soundKey.isBlank()) {
            return;
        }
        try {
            Key key = Key.key(soundKey.contains(":") ? soundKey : "minecraft:" + soundKey);
            Sound sound = Sound.sound(key, Sound.Source.MASTER, volume, pitch);
            player.playSound(sound);
        } catch (Exception ignored) {
            // Invalid sound key in config
        }
    }
}
