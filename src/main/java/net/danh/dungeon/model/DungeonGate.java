package net.danh.dungeon.model;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonGate {

    private final String id;
    private final int openAtWave;
    private final int lockAtWave;
    private final Material closedMaterial;
    private final List<Location> absoluteBlocks;
    private final List<RelativeVector> relativeBlocks;
    private boolean opened = false;

    public DungeonGate(@NotNull String id, int openAtWave, @NotNull Material closedMaterial,
                       @NotNull List<Location> absoluteBlocks, @NotNull List<RelativeVector> relativeBlocks) {
        this(id, openAtWave, -1, closedMaterial, absoluteBlocks, relativeBlocks);
    }

    public DungeonGate(@NotNull String id, int openAtWave, int lockAtWave, @NotNull Material closedMaterial,
                       @NotNull List<Location> absoluteBlocks, @NotNull List<RelativeVector> relativeBlocks) {
        this.id = id;
        this.openAtWave = openAtWave;
        this.lockAtWave = lockAtWave;
        this.closedMaterial = closedMaterial;
        this.absoluteBlocks = new ArrayList<>(absoluteBlocks);
        this.relativeBlocks = new ArrayList<>(relativeBlocks);
    }

    @NotNull
    public String getId() {
        return id;
    }

    public int getOpenAtWave() {
        return openAtWave;
    }

    public int getLockAtWave() {
        return lockAtWave;
    }

    @NotNull
    public Material getClosedMaterial() {
        return closedMaterial;
    }

    @NotNull
    public List<Location> getAbsoluteBlocks() {
        return absoluteBlocks;
    }

    @NotNull
    public List<RelativeVector> getRelativeBlocks() {
        return relativeBlocks;
    }

    public boolean isOpened() {
        return opened;
    }

    public void open(@Nullable Location origin) {
        List<Location> targetLocations = resolveLocations(origin);
        for (Location loc : targetLocations) {
            Block block = loc.getBlock();
            block.setType(Material.AIR);
        }
        this.opened = true;
    }

    public void close(@Nullable Location origin) {
        List<Location> targetLocations = resolveLocations(origin);
        for (Location loc : targetLocations) {
            Block block = loc.getBlock();
            block.setType(closedMaterial);
        }
        this.opened = false;
    }

    @NotNull
    public List<Location> resolveLocations(@Nullable Location origin) {
        List<Location> resolved = new ArrayList<>(absoluteBlocks);
        if (origin != null && !relativeBlocks.isEmpty()) {
            for (RelativeVector rel : relativeBlocks) {
                resolved.add(rel.toLocation(origin));
            }
        }
        return resolved;
    }

    @Nullable
    public static DungeonGate fromSection(@NotNull String id, @Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        int openAtWave = section.getInt("open-at-wave", 2);
        int lockAtWave = section.getInt("lock-at-wave", -1);
        String matStr = section.getString("closed-material", "IRON_BARS");
        Material material = Material.matchMaterial(matStr);
        if (material == null) {
            material = Material.IRON_BARS;
        }

        List<Location> abs = new ArrayList<>();
        ConfigurationSection absSection = section.getConfigurationSection("blocks");
        if (absSection != null) {
            for (String key : absSection.getKeys(false)) {
                Location loc = LocationUtil.fromSection(absSection.getConfigurationSection(key));
                if (loc != null) {
                    abs.add(loc);
                }
            }
        }

        List<RelativeVector> rel = new ArrayList<>();
        ConfigurationSection relSection = section.getConfigurationSection("relative-blocks");
        if (relSection != null) {
            for (String key : relSection.getKeys(false)) {
                RelativeVector vec = RelativeVector.fromSection(relSection.getConfigurationSection(key));
                if (vec != null) {
                    rel.add(vec);
                }
            }
        }

        return new DungeonGate(id, openAtWave, lockAtWave, material, abs, rel);
    }

    public void toSection(@NotNull ConfigurationSection section) {
        section.set("open-at-wave", openAtWave);
        if (lockAtWave > 0) {
            section.set("lock-at-wave", lockAtWave);
        }
        section.set("closed-material", closedMaterial.name());

        if (!absoluteBlocks.isEmpty()) {
            ConfigurationSection absSection = section.createSection("blocks");
            int i = 0;
            for (Location loc : absoluteBlocks) {
                LocationUtil.toSection(absSection.createSection(String.valueOf(++i)), loc);
            }
        }

        if (!relativeBlocks.isEmpty()) {
            ConfigurationSection relSection = section.createSection("relative-blocks");
            int i = 0;
            for (RelativeVector vec : relativeBlocks) {
                vec.toSection(relSection.createSection(String.valueOf(++i)));
            }
        }
    }
}
