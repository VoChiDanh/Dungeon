package net.danh.dungeon.snapshot;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PlayerSnapshotManager {

    private final Dungeon plugin;
    private final File snapshotsFolder;
    private final Map<UUID, PlayerSnapshot> activeSnapshots = new ConcurrentHashMap<>();

    public PlayerSnapshotManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.snapshotsFolder = new File(plugin.getDataFolder(), "data/snapshots");
        if (!snapshotsFolder.exists()) {
            snapshotsFolder.mkdirs();
        }
    }

    public void takeSnapshot(@NotNull Player player, boolean clearInventory) {
        PlayerSnapshot snapshot = new PlayerSnapshot(player);
        activeSnapshots.put(player.getUniqueId(), snapshot);

        // Transactional save to disk
        File snapshotFile = new File(snapshotsFolder, player.getUniqueId() + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        snapshot.saveToSection(config);
        try {
            config.save(snapshotFile);
        } catch (IOException e) {
            plugin.getComponentLogger().error(Component.text("Failed to save player snapshot for " + player.getName() + ": " + e.getMessage()));
        }

        if (clearInventory) {
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.getInventory().setItemInOffHand(null);
        }
    }

    public boolean restoreSnapshot(@NotNull Player player) {
        UUID uuid = player.getUniqueId();
        PlayerSnapshot snapshot = activeSnapshots.remove(uuid);

        File snapshotFile = new File(snapshotsFolder, uuid + ".yml");
        if (snapshot == null && snapshotFile.exists()) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(snapshotFile);
            snapshot = PlayerSnapshot.loadFromSection(config);
        }

        if (snapshot != null) {
            snapshot.restoreToPlayer(player);
            if (snapshotFile.exists()) {
                snapshotFile.delete();
            }
            return true;
        }

        return false;
    }

    public boolean hasSnapshot(@NotNull UUID uuid) {
        if (activeSnapshots.containsKey(uuid)) {
            return true;
        }
        File snapshotFile = new File(snapshotsFolder, uuid + ".yml");
        return snapshotFile.exists();
    }
}
