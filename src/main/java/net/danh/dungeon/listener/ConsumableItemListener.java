package net.danh.dungeon.listener;

import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.lives.PlayerLivesData;
import net.danh.dungeon.util.DungeonItemFactory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ConsumableItemListener implements Listener {

    private final Dungeon plugin;

    public ConsumableItemListener(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(@NotNull PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();
        DungeonItemFactory factory = plugin.getItemFactory();
        String type = factory.getItemType(item);
        if (type == null || DungeonItemFactory.TYPE_DUNGEON_KEY.equals(type)) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);

        switch (type) {
            case DungeonItemFactory.TYPE_LIFE_CRYSTAL -> {
                PlayerLivesData data = plugin.getLivesManager().getOrCreateCached(player.getUniqueId());
                if (data.getLives() >= data.getMaxLives()) {
                    plugin.getMessageManager().sendMessage(player, "lives.already-full");
                    return;
                }
                consumeOne(item);
                plugin.getLivesManager().addLives(player.getUniqueId(), 1);
                plugin.getMessageManager().sendMessage(player, "lives.crystal-used", Map.of(
                        "lives", String.valueOf(data.getLives()),
                        "max", String.valueOf(data.getMaxLives())
                ));
            }
            case DungeonItemFactory.TYPE_COOLDOWN_RESET -> {
                consumeOne(item);
                plugin.getCooldownManager().resetAllCooldowns(player.getUniqueId());
                plugin.getMessageManager().sendMessage(player, "cooldown.reset-ticket-used");
            }
            case DungeonItemFactory.TYPE_COOLDOWN_REDUCE -> {
                String rawSec = factory.getItemValue(item);
                int seconds = 60;
                if (rawSec != null) {
                    try {
                        seconds = Math.max(1, Integer.parseInt(rawSec));
                    } catch (NumberFormatException ignored) {
                    }
                }
                consumeOne(item);
                plugin.getCooldownManager().reduceAllCooldowns(player.getUniqueId(), seconds);
                plugin.getMessageManager().sendMessage(player, "cooldown.reduce-ticket-used",
                        Map.of("seconds", String.valueOf(seconds)));
            }
            default -> {
            }
        }
    }

    private void consumeOne(@NotNull ItemStack item) {
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            item.setAmount(0);
        }
    }
}
