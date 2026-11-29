package net.danh.dungeon.model;

import net.danh.dungeon.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record MobSpawnerPoint(
        @Nullable Location absoluteLocation,
        @Nullable RelativeVector relativeOffset
) {
    public static MobSpawnerPoint absolute(@NotNull Location location) {
        return new MobSpawnerPoint(location, null);
    }

    public static MobSpawnerPoint relative(@NotNull RelativeVector offset) {
        return new MobSpawnerPoint(null, offset);
    }

    @Nullable
    public Location resolve(@Nullable Location origin) {
        if (absoluteLocation != null) {
            return absoluteLocation;
        }
        if (relativeOffset != null && origin != null) {
            return relativeOffset.toLocation(origin);
        }
        return null;
    }

    @Nullable
    public static MobSpawnerPoint fromSection(@Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        if (section.contains("world")) {
            Location loc = LocationUtil.fromSection(section);
            return loc != null ? absolute(loc) : null;
        } else if (section.contains("dx")) {
            RelativeVector rel = RelativeVector.fromSection(section);
            return rel != null ? relative(rel) : null;
        }
        return null;
    }

    public void toSection(@NotNull ConfigurationSection section) {
        if (absoluteLocation != null) {
            LocationUtil.toSection(section, absoluteLocation);
        } else if (relativeOffset != null) {
            relativeOffset.toSection(section);
        }
    }
}
