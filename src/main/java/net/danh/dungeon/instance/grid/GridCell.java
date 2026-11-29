package net.danh.dungeon.instance.grid;

import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public record GridCell(
        int cellX,
        int cellZ,
        int spacing,
        @NotNull World world
) {
    public double getCenterX() {
        return (double) cellX * spacing;
    }

    public double getCenterY() {
        return 64.0;
    }

    public double getCenterZ() {
        return (double) cellZ * spacing;
    }

    @NotNull
    public Location getCenterLocation() {
        return new Location(world, getCenterX(), getCenterY(), getCenterZ());
    }

    @NotNull
    public Location getMinLocation(int width, int length) {
        int halfW = width / 2;
        int halfL = length / 2;
        return new Location(world, getCenterX() - halfW, 0, getCenterZ() - halfL);
    }

    @NotNull
    public Location getMaxLocation(int width, int height, int length) {
        int halfW = width / 2;
        int halfL = length / 2;
        return new Location(world, getCenterX() + halfW, getCenterY() + height + 10, getCenterZ() + halfL);
    }
}
