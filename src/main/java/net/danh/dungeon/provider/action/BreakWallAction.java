package net.danh.dungeon.provider.action;

import java.util.HashMap;
import java.util.Map;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

public final class BreakWallAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "BREAK_WALL";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location triggerLoc;
        private final Map<Location, BlockData> removedBlocks = new HashMap<>();
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.triggerLoc = context.resolveLocation(config.getString("trigger", "0,64,0"));
            if (triggerLoc == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
        }

        @Override
        public void onBlockBreak(@NotNull StageActionContext context, @NotNull BlockBreakEvent event) {
            if (completed || triggerLoc == null) {
                return;
            }
            Block b = event.getBlock();
            if (!b.getWorld().equals(triggerLoc.getWorld())
                    || b.getX() != triggerLoc.getBlockX()
                    || b.getY() != triggerLoc.getBlockY()
                    || b.getZ() != triggerLoc.getBlockZ()) {
                return;
            }
            event.setCancelled(false);
            event.setDropItems(false);
            breakWall(context);
            completed = true;
        }

        private void breakWall(@NotNull StageActionContext context) {
            Location c1 = context.resolveLocation(config.getString("corner1"));
            Location c2 = context.resolveLocation(config.getString("corner2"));
            if (c1 == null || c2 == null || c1.getWorld() == null) {
                return;
            }
            int minX = Math.min(c1.getBlockX(), c2.getBlockX());
            int maxX = Math.max(c1.getBlockX(), c2.getBlockX());
            int minY = Math.min(c1.getBlockY(), c2.getBlockY());
            int maxY = Math.max(c1.getBlockY(), c2.getBlockY());
            int minZ = Math.min(c1.getBlockZ(), c2.getBlockZ());
            int maxZ = Math.max(c1.getBlockZ(), c2.getBlockZ());
            int vol = (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
            if (vol > 5000) {
                return;
            }
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        Block block = c1.getWorld().getBlockAt(x, y, z);
                        removedBlocks.put(block.getLocation(), block.getBlockData());
                        block.setType(Material.AIR, false);
                    }
                }
            }
            ActionHelper.playSoundAll(context, "entity.generic.explode");
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            ActionHelper.restoreBlocks(removedBlocks);
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
