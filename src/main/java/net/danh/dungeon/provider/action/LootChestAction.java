package net.danh.dungeon.provider.action;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class LootChestAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "LOOT_CHEST";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private Location chestLoc;
        private boolean perPlayer;
        private String requiredKey;
        private final Set<UUID> lootedPlayers = new HashSet<>();
        private boolean sharedLooted;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            this.chestLoc = context.resolveLocation(config.getString("location", "0,64,0"));
            this.perPlayer = config.getBoolean("per_player", false);
            this.requiredKey = config.getString("required_key", "NONE");
            if (chestLoc == null) {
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
            if (b == null || chestLoc == null || !b.getWorld().equals(chestLoc.getWorld())
                    || b.getLocation().distanceSquared(chestLoc) > 2.5) {
                return;
            }
            event.setCancelled(true);
            Player player = event.getPlayer();
            if (perPlayer && lootedPlayers.contains(player.getUniqueId())) {
                return;
            }
            if (!perPlayer && sharedLooted) {
                return;
            }
            if (!"NONE".equalsIgnoreCase(requiredKey)) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (!context.getPlugin().getItemFactory().isDungeonKey(hand, requiredKey)) {
                    context.getPlugin().getMessageManager().sendMessage(player, "dungeon.action-need-key",
                            Map.of("key", requiredKey));
                    return;
                }
                if (hand.getAmount() > 1) {
                    hand.setAmount(hand.getAmount() - 1);
                } else {
                    player.getInventory().setItemInMainHand(null);
                }
            }

            ChestHolder holder = new ChestHolder(context, config, () -> {
                if (perPlayer) {
                    lootedPlayers.add(player.getUniqueId());
                    if (lootedPlayers.size() >= context.getOnlineAlivePlayers().size()) {
                        completed = true;
                    }
                } else {
                    sharedLooted = true;
                    completed = true;
                }
            });
            player.openInventory(holder.getInventory());
            ActionHelper.playSoundAll(context, "block.chest.open");
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }

    private static final class ChestHolder implements CustomGUI {
        private final Inventory inventory;
        private final Runnable onCloseCallback;

        private ChestHolder(@NotNull StageActionContext context, @NotNull ConfigurationSection config,
                            @NotNull Runnable onCloseCallback) {
            this.onCloseCallback = onCloseCallback;
            String title = config.getString("title", "<gold>Treasure Chest</gold>");
            this.inventory = Bukkit.createInventory(this, 27, TextUtil.parse(title));
            ConfigurationSection items = config.getConfigurationSection("items");
            if (items != null) {
                for (String slotKey : items.getKeys(false)) {
                    int slot;
                    try {
                        slot = Integer.parseInt(slotKey);
                    } catch (NumberFormatException ignored) {
                        continue;
                    }
                    if (slot < 0 || slot >= 27) {
                        continue;
                    }
                    ItemStack item = ActionHelper.parseItemData(context.getPlugin(), items.getString(slotKey, ""));
                    if (item != null) {
                        inventory.setItem(slot, item);
                    }
                }
            }
        }

        @Override
        @NotNull
        public Inventory getInventory() {
            return inventory;
        }

        @Override
        public void handleClick(@NotNull InventoryClickEvent event) {
            // Allow taking items from the loot chest
            if (event.getClickedInventory() == inventory) {
                event.setCancelled(false);
            }
        }

        @Override
        public void handleClose(@NotNull InventoryCloseEvent event) {
            onCloseCallback.run();
        }
    }
}
