package net.danh.dungeon.instance.grid;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import net.danh.dungeon.Dungeon;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class GridSpaceManager {

    private final Dungeon plugin;
    private final Queue<GridCell> availableCells = new ConcurrentLinkedQueue<>();
    private final AtomicInteger nextCellIndex = new AtomicInteger(0);

    public GridSpaceManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @NotNull
    public GridCell acquireCell(@NotNull World world) {
        GridCell cell = availableCells.poll();
        if (cell != null && cell.world().equals(world)) {
            return cell;
        }

        int index = nextCellIndex.getAndIncrement();
        // Distribute cells in a simple grid
        int spacing = plugin.getConfigManager().getGridSpacing();
        int cols = 100;
        int cellX = index % cols;
        int cellZ = index / cols;

        return new GridCell(cellX, cellZ, spacing, world);
    }

    public void releaseCell(@NotNull GridCell cell) {
        availableCells.offer(cell);
    }
}
