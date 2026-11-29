package net.danh.dungeon.model;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record RelativeVector(
        double dx,
        double dy,
        double dz,
        float yaw,
        float pitch
) {
    public static RelativeVector of(double dx, double dy, double dz) {
        return new RelativeVector(dx, dy, dz, 0.0f, 0.0f);
    }

    public static RelativeVector fromLocations(@NotNull Location target, @NotNull Location origin) {
        double dx = target.getX() - origin.getX();
        double dy = target.getY() - origin.getY();
        double dz = target.getZ() - origin.getZ();
        return new RelativeVector(round(dx, 2), round(dy, 2), round(dz, 2), target.getYaw(), target.getPitch());
    }

    @NotNull
    public Location toLocation(@NotNull Location origin) {
        World world = origin.getWorld();
        return new Location(world, origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz, yaw, pitch);
    }

    @Nullable
    public static RelativeVector fromSection(@Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        double dx = section.getDouble("dx", 0.0);
        double dy = section.getDouble("dy", 0.0);
        double dz = section.getDouble("dz", 0.0);
        float yaw = (float) section.getDouble("yaw", 0.0);
        float pitch = (float) section.getDouble("pitch", 0.0);
        return new RelativeVector(dx, dy, dz, yaw, pitch);
    }

    public void toSection(@NotNull ConfigurationSection section) {
        section.set("dx", round(dx, 2));
        section.set("dy", round(dy, 2));
        section.set("dz", round(dz, 2));
        section.set("yaw", round(yaw, 2));
        section.set("pitch", round(pitch, 2));
    }

    private static double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }
}
