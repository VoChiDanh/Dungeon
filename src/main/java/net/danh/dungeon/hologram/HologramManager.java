package net.danh.dungeon.hologram;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.database.TopCategory;
import net.danh.dungeon.database.TopRecord;
import net.danh.dungeon.database.TopStatRecord;
import net.danh.dungeon.util.LocationUtil;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HologramManager {

    private final Dungeon plugin;
    private final File file;
    private final Map<String, HologramEntry> holograms = new ConcurrentHashMap<>();
    private BukkitTask updateTask;

    public static final class HologramEntry {
        private final String id;
        private final String arenaId;
        private final TopCategory category;
        private Location location;
        private UUID entityUuid;

        public HologramEntry(@NotNull String id, @NotNull String arenaId, @NotNull TopCategory category, @NotNull Location location) {
            this.id = id;
            this.arenaId = arenaId;
            this.category = category;
            this.location = location;
        }

        @NotNull
        public String getId() {
            return id;
        }

        @NotNull
        public String getArenaId() {
            return arenaId;
        }

        @NotNull
        public TopCategory getCategory() {
            return category;
        }

        @NotNull
        public Location getLocation() {
            return location;
        }

        public void setLocation(@NotNull Location location) {
            this.location = location;
        }

        @Nullable
        public UUID getEntityUuid() {
            return entityUuid;
        }

        public void setEntityUuid(@Nullable UUID entityUuid) {
            this.entityUuid = entityUuid;
        }
    }

    public HologramManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/holograms.yml");
        load();
        startUpdateTask();
    }

    public void reload() {
        despawnAll();
        holograms.clear();
        load();
        updateAll();
    }

    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        despawnAll();
    }

    private void startUpdateTask() {
        long intervalTicks = Math.max(20L,
                plugin.getConfigManager().getRawConfig().getLong("hologram-leaderboard.update-interval-seconds", 300L) * 20L);
        this.updateTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, 40L, intervalTicks);
    }

    public void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (String key : cfg.getKeys(false)) {
            ConfigurationSection sec = cfg.getConfigurationSection(key);
            if (sec == null) {
                continue;
            }
            String arenaId = sec.getString("arena", "");
            TopCategory category = TopCategory.fromKey(sec.getString("category", "fastest"));
            Location loc = LocationUtil.fromSection(sec.getConfigurationSection("location"));
            if (!arenaId.isEmpty() && category != null && loc != null && loc.getWorld() != null) {
                holograms.put(key, new HologramEntry(key, arenaId, category, loc));
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (HologramEntry entry : holograms.values()) {
            ConfigurationSection sec = cfg.createSection(entry.getId());
            sec.set("arena", entry.getArenaId());
            sec.set("category", entry.getCategory().getKey());
            LocationUtil.toSection(sec.createSection("location"), entry.getLocation());
        }
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getComponentLogger().error(Component.text("Failed to save holograms.yml: " + e.getMessage()));
        }
    }

    @NotNull
    public String createHologram(@NotNull String arenaId, @NotNull TopCategory category, @NotNull Location location) {
        String id = arenaId.toLowerCase() + "_" + category.getKey() + "_" + (holograms.size() + 1);
        HologramEntry entry = new HologramEntry(id, arenaId.toLowerCase(), category, location.clone());
        holograms.put(id, entry);
        save();
        updateEntry(entry);
        return id;
    }

    public boolean moveHologram(@NotNull String id, @NotNull Location newLocation) {
        HologramEntry entry = holograms.get(id);
        if (entry == null) {
            return false;
        }
        despawnEntry(entry);
        entry.setLocation(newLocation.clone());
        save();
        updateEntry(entry);
        return true;
    }

    public boolean deleteHologram(@NotNull String id) {
        HologramEntry entry = holograms.remove(id);
        if (entry == null) {
            return false;
        }
        despawnEntry(entry);
        save();
        return true;
    }

    public void updateAll() {
        for (HologramEntry entry : holograms.values()) {
            updateEntry(entry);
        }
    }

    private void updateEntry(@NotNull HologramEntry entry) {
        int limit = plugin.getConfigManager().getLeaderboardMaxEntries();
        if (entry.getCategory() == TopCategory.FASTEST_TIME || entry.getCategory() == TopCategory.PARTY_FASTEST_TIME) {
            var future = entry.getCategory() == TopCategory.PARTY_FASTEST_TIME
                    ? plugin.getTopManager().getTopPartyRecords(entry.getArenaId(), limit)
                    : plugin.getTopManager().getTopRecords(entry.getArenaId(), limit);
            future.thenAccept(records -> Bukkit.getScheduler().runTask(plugin, () -> applyTimeText(entry, records)));
        } else {
            plugin.getTopManager().getTopStatRecords(entry.getArenaId(), entry.getCategory(), limit)
                    .thenAccept(records -> Bukkit.getScheduler().runTask(plugin, () -> applyStatText(entry, records)));
        }
    }

    private void applyTimeText(@NotNull HologramEntry entry, @NotNull List<TopRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(entry));
        String lineFmt = plugin.getConfigManager().getRawConfig().getString(
                "hologram-leaderboard.line-format", "<yellow>#<rank></yellow> <white><name></white> <gray>-</gray> <aqua><value></aqua>");
        for (int i = 0; i < records.size(); i++) {
            TopRecord rec = records.get(i);
            sb.append("\n").append(TextUtil.replace(lineFmt, Map.of(
                    "rank", String.valueOf(i + 1),
                    "name", rec.playerNames(),
                    "value", TextUtil.formatTime(rec.clearTimeSeconds())
            )));
        }
        spawnOrUpdateDisplay(entry, TextUtil.parse(sb.toString()));
    }

    private void applyStatText(@NotNull HologramEntry entry, @NotNull List<TopStatRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(entry));
        String lineFmt = plugin.getConfigManager().getRawConfig().getString(
                "hologram-leaderboard.line-format", "<yellow>#<rank></yellow> <white><name></white> <gray>-</gray> <aqua><value></aqua>");
        for (int i = 0; i < records.size(); i++) {
            TopStatRecord rec = records.get(i);
            sb.append("\n").append(TextUtil.replace(lineFmt, Map.of(
                    "rank", String.valueOf(i + 1),
                    "name", rec.playerName(),
                    "value", String.valueOf(rec.value())
            )));
        }
        spawnOrUpdateDisplay(entry, TextUtil.parse(sb.toString()));
    }

    @NotNull
    private String formatHeader(@NotNull HologramEntry entry) {
        String header = plugin.getConfigManager().getRawConfig().getString(
                "hologram-leaderboard.header", "<gradient:#ffd700:#ffaa00><bold>TOP <category> - <arena></bold></gradient>");
        return TextUtil.replace(header, Map.of(
                "category", entry.getCategory().name(),
                "arena", entry.getArenaId()
        ));
    }

    private void spawnOrUpdateDisplay(@NotNull HologramEntry entry, @NotNull Component text) {
        Location loc = entry.getLocation();
        if (loc.getWorld() == null) {
            return;
        }
        TextDisplay display = null;
        if (entry.getEntityUuid() != null) {
            Entity ent = Bukkit.getEntity(entry.getEntityUuid());
            if (ent instanceof TextDisplay td && td.isValid()) {
                display = td;
            }
        }
        if (display == null) {
            display = loc.getWorld().spawn(loc, TextDisplay.class, td -> {
                td.setBillboard(Display.Billboard.CENTER);
                td.setPersistent(false);
                float range = (float) plugin.getConfigManager().getRawConfig().getDouble("hologram-leaderboard.view-range", 64.0);
                td.setViewRange(range);
            });
            entry.setEntityUuid(display.getUniqueId());
        }
        display.text(text);
    }

    private void despawnEntry(@NotNull HologramEntry entry) {
        if (entry.getEntityUuid() != null) {
            Entity ent = Bukkit.getEntity(entry.getEntityUuid());
            if (ent != null) {
                ent.remove();
            }
            entry.setEntityUuid(null);
        }
    }

    private void despawnAll() {
        for (HologramEntry entry : holograms.values()) {
            despawnEntry(entry);
        }
    }

    @NotNull
    public Collection<String> getHologramIds() {
        return Collections.unmodifiableSet(holograms.keySet());
    }
}
