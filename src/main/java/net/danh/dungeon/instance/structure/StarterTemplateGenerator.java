package net.danh.dungeon.instance.structure;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

public final class StarterTemplateGenerator {

    private StarterTemplateGenerator() {
        // Utility class
    }

    public static void generateStarterRoom(@NotNull Location center) {
        World world = center.getWorld();
        if (world == null) return;

        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        int radius = 7; // 15x15
        int height = 5;

        // Build floor, walls, ceiling
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                // Floor
                Block floor = world.getBlockAt(cx + x, cy - 1, cz + z);
                if (x == 0 && z == 0) {
                    floor.setType(Material.GOLD_BLOCK, false);
                } else {
                    floor.setType(Material.STONE_BRICKS, false);
                }

                // Air inside
                for (int y = 0; y < height; y++) {
                    Block inside = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (x == -radius || x == radius || z == -radius || z == radius) {
                        // Wall
                        inside.setType(Material.DEEPSLATE_BRICKS, false);
                    } else {
                        inside.setType(Material.AIR, false);
                    }
                }

                // Ceiling
                Block ceiling = world.getBlockAt(cx + x, cy + height, cz + z);
                ceiling.setType(Material.SMOOTH_STONE_SLAB, false);
            }
        }

        // Add lighting lanterns
        world.getBlockAt(cx, cy + height - 1, cz).setType(Material.LANTERN, false);
        world.getBlockAt(cx - radius + 2, cy + height - 1, cz - radius + 2).setType(Material.LANTERN, false);
        world.getBlockAt(cx + radius - 2, cy + height - 1, cz - radius + 2).setType(Material.LANTERN, false);
        world.getBlockAt(cx - radius + 2, cy + height - 1, cz + radius - 2).setType(Material.LANTERN, false);
        world.getBlockAt(cx + radius - 2, cy + height - 1, cz + radius - 2).setType(Material.LANTERN, false);
    }
}
