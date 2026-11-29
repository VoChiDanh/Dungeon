package net.danh.dungeon.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LocationUtil {

    private LocationUtil() {
        // Utility class
    }

    @Nullable
    public static Location fromSection(@Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        String worldName = section.getString("world");
        if (worldName == null) {
            return null;
        }
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        double x = section.getDouble("x", 0.0);
        double y = section.getDouble("y", 64.0);
        double z = section.getDouble("z", 0.0);
        float yaw = (float) section.getDouble("yaw", 0.0);
        float pitch = (float) section.getDouble("pitch", 0.0);

        return new Location(world, x, y, z, yaw, pitch);
    }

    public static void toSection(@NotNull ConfigurationSection section, @Nullable Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        section.set("world", location.getWorld().getName());
        section.set("x", round(location.getX(), 2));
        section.set("y", round(location.getY(), 2));
        section.set("z", round(location.getZ(), 2));
        section.set("yaw", round(location.getYaw(), 2));
        section.set("pitch", round(location.getPitch(), 2));
    }

    private static double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }
}
