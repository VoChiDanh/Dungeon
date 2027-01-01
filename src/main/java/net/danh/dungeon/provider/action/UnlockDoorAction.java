package net.danh.dungeon.provider.action;

import java.util.HashMap;
import java.util.Map;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class UnlockDoorAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "UNLOCK_DOOR";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location triggerLoc;
        private String keyId;
        private final Map<Location, BlockData> removedBlocks = new HashMap<>();
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.triggerLoc = context.resolveLocation(config.getString("trigger", "0,64,0"));
            this.keyId = config.getString("key_id", "gate_key");
            if (triggerLoc == null) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || triggerLoc == null || triggerLoc.getWorld() == null) {
                return;
            }
            try {
                Particle particle = Particle.valueOf(config.getString("particle", "SOUL_FIRE_FLAME").toUpperCase());
                triggerLoc.getWorld().spawnParticle(particle, triggerLoc.clone().add(0.5, 1.0, 0.5), 4, 0.2, 0.2, 0.2, 0.01);
            } catch (IllegalArgumentException ignored) {
            }
        }

        @Override
        public void onPlayerInteract(@NotNull StageActionContext context, @NotNull PlayerInteractEvent event) {
            if (completed || event.getHand() != EquipmentSlot.HAND || event.getClickedBlock() == null) {
                return;
            }
            Block clicked = event.getClickedBlock();
            if (triggerLoc == null || !clicked.getWorld().equals(triggerLoc.getWorld())
                    || clicked.getLocation().distanceSquared(triggerLoc) > 4.0) {
                return;
            }
            Player player = event.getPlayer();
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (!"NONE".equalsIgnoreCase(keyId) && !context.getPlugin().getItemFactory().isDungeonKey(hand, keyId)) {
                context.getPlugin().getMessageManager().sendMessage(player, "dungeon.action-need-key",
                        Map.of("key", keyId));
                return;
            }
            event.setCancelled(true);
            if (!"NONE".equalsIgnoreCase(keyId)) {
                if (hand.getAmount() > 1) {
                    hand.setAmount(hand.getAmount() - 1);
                } else {
                    player.getInventory().setItemInMainHand(null);
                }
            }
            openDoor(context);
            completed = true;
        }

        private void openDoor(@NotNull StageActionContext context) {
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
                        Block b = c1.getWorld().getBlockAt(x, y, z);
                        removedBlocks.put(b.getLocation(), b.getBlockData());
                        b.setType(Material.AIR, false);
                    }
                }
            }
            ActionHelper.playSoundAll(context, "block.iron_door.open");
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
