package net.danh.dungeon.cooldown;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonArena;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class CooldownManager {

    private final Dungeon plugin;
    private final File file;
    private final Map<UUID, Map<String, Long>> playerCooldowns = new ConcurrentHashMap<>();

    public CooldownManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/cooldowns.yml");
        if (this.file.getParentFile() != null && !this.file.getParentFile().exists()) {
            this.file.getParentFile().mkdirs();
        }
        load();
    }

    public void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String uuidStr : config.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                ConfigurationSection sec = config.getConfigurationSection(uuidStr);
                if (sec != null) {
                    Map<String, Long> arenaMap = new ConcurrentHashMap<>();
                    for (String arenaId : sec.getKeys(false)) {
                        long expireAt = sec.getLong(arenaId);
                        if (expireAt > System.currentTimeMillis()) {
                            arenaMap.put(arenaId.toLowerCase(), expireAt);
                        }
                    }
                    if (!arenaMap.isEmpty()) {
                        playerCooldowns.put(uuid, arenaMap);
                    }
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Map<String, Long>> entry : playerCooldowns.entrySet()) {
            String uuidStr = entry.getKey().toString();
            ConfigurationSection sec = config.createSection(uuidStr);
            for (Map.Entry<String, Long> arenaEntry : entry.getValue().entrySet()) {
                if (arenaEntry.getValue() > now) {
                    sec.set(arenaEntry.getKey(), arenaEntry.getValue());
                }
            }
        }
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getComponentLogger().error(Component.text("Failed to save cooldowns.yml: " + e.getMessage()));
        }
    }

    public boolean isOnCooldown(@NotNull UUID playerUuid, @NotNull DungeonArena arena) {
        if (arena.getCooldownSeconds() <= 0) {
            return false;
        }
        Map<String, Long> arenaMap = playerCooldowns.get(playerUuid);
        if (arenaMap == null) {
            return false;
        }
        Long expireAt = arenaMap.get(arena.getId().toLowerCase());
        if (expireAt == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expireAt) {
            arenaMap.remove(arena.getId().toLowerCase());
            return false;
        }
        return true;
    }

    public long getRemainingCooldownSeconds(@NotNull UUID playerUuid, @NotNull DungeonArena arena) {
        return getRemainingCooldownSeconds(playerUuid, arena.getId());
    }

    public long getRemainingCooldownSeconds(@NotNull UUID playerUuid, @NotNull String arenaId) {
        Map<String, Long> arenaMap = playerCooldowns.get(playerUuid);
        if (arenaMap == null) return 0;
        Long expireAt = arenaMap.get(arenaId.toLowerCase());
        if (expireAt == null) return 0;
        long diff = expireAt - System.currentTimeMillis();
        return Math.max(0, diff / 1000L);
    }

    public void applyCooldown(@NotNull UUID playerUuid, @NotNull DungeonArena arena) {
        applyCooldownSeconds(playerUuid, arena.getId(), arena.getCooldownSeconds());
    }

    public void applyCooldownSeconds(@NotNull UUID playerUuid, @NotNull String arenaId, int seconds) {
        if (seconds <= 0) return;
        long expireAt = System.currentTimeMillis() + (seconds * 1000L);
        playerCooldowns.computeIfAbsent(playerUuid, k -> new ConcurrentHashMap<>())
                .put(arenaId.toLowerCase(), expireAt);
        plugin.getDatabaseManager().savePlayerCooldown(playerUuid, arenaId, expireAt);
    }

    public void loadForPlayer(@NotNull UUID playerUuid) {
        plugin.getDatabaseManager().loadPlayerCooldowns(playerUuid).thenAccept(dbMap -> {
            if (!dbMap.isEmpty()) {
                playerCooldowns.computeIfAbsent(playerUuid, k -> new ConcurrentHashMap<>()).putAll(dbMap);
            }
        });
    }

    public void resetCooldown(@NotNull UUID playerUuid, @Nullable String arenaId) {
        if (arenaId == null) {
            resetAllCooldowns(playerUuid);
        } else {
            Map<String, Long> map = playerCooldowns.get(playerUuid);
            if (map != null) {
                map.remove(arenaId.toLowerCase());
            }
            plugin.getDatabaseManager().savePlayerCooldown(playerUuid, arenaId, 0L);
        }
    }

    public void unloadPlayer(@NotNull UUID playerUuid) {
        playerCooldowns.remove(playerUuid);
    }

    public void resetAllCooldowns(@NotNull UUID playerUuid) {
        Map<String, Long> map = playerCooldowns.remove(playerUuid);
        if (map != null) {
            for (String arenaId : map.keySet()) {
                plugin.getDatabaseManager().savePlayerCooldown(playerUuid, arenaId, 0L);
            }
        }
    }

    public void reduceAllCooldowns(@NotNull UUID playerUuid, long seconds) {
        if (seconds <= 0) return;
        Map<String, Long> map = playerCooldowns.get(playerUuid);
        if (map == null || map.isEmpty()) return;
        long reduceMs = seconds * 1000L;
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            long newExpire = entry.getValue() - reduceMs;
            if (newExpire <= now) {
                map.remove(entry.getKey());
                plugin.getDatabaseManager().savePlayerCooldown(playerUuid, entry.getKey(), 0L);
            } else {
                entry.setValue(newExpire);
                plugin.getDatabaseManager().savePlayerCooldown(playerUuid, entry.getKey(), newExpire);
            }
        }
    }
}
