package net.danh.dungeon.provider.action;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Powerable;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

public final class LeverPuzzleAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "LEVER_PUZZLE";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private final List<Location> leverOrder = new ArrayList<>();
        private int currentIndex;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            for (String raw : config.getStringList("levers")) {
                Location loc = context.resolveLocation(raw);
                if (loc != null) {
                    leverOrder.add(loc);
                }
            }
            if (leverOrder.isEmpty()) {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
        }

        @Override
        public void onPlayerInteract(@NotNull StageActionContext context, @NotNull PlayerInteractEvent event) {
            if (completed || event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
                return;
            }
            Block b = event.getClickedBlock();
            if (b == null) {
                return;
            }
            int matchedIdx = -1;
            for (int i = 0; i < leverOrder.size(); i++) {
                Location l = leverOrder.get(i);
                if (b.getWorld().equals(l.getWorld())
                        && b.getX() == l.getBlockX()
                        && b.getY() == l.getBlockY()
                        && b.getZ() == l.getBlockZ()) {
                    matchedIdx = i;
                    break;
                }
            }
            if (matchedIdx == -1) {
                return;
            }

            if (matchedIdx == currentIndex) {
                currentIndex++;
                ActionHelper.playSoundAll(context, "block.note_block.chime");
                if (currentIndex >= leverOrder.size()) {
                    completed = true;
                }
            } else {
                currentIndex = 0;
                for (Location l : leverOrder) {
                    if (l.getWorld() != null) {
                        Block leverBlock = l.getBlock();
                        if (leverBlock.getBlockData() instanceof Powerable powerable && powerable.isPowered()) {
                            powerable.setPowered(false);
                            leverBlock.setBlockData(powerable);
                        }
                    }
                }
                ActionHelper.playSoundAll(context, "block.note_block.bass");
                int penalty = Math.max(0, config.getInt("fail_time_penalty", 5));
                for (int i = 0; i < penalty; i++) {
                    context.getSession().decrementRemainingTime();
                }
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
