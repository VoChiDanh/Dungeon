package net.danh.dungeon.hook.mythic;

import io.lumine.mythic.bukkit.MythicBukkit;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class MythicItemRewardProvider implements RewardProvider {

    @Override
    @NotNull
    public String getId() {
        return "MYTHIC_ITEM";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        String itemId = config.getString("item-id");
        if (itemId == null || itemId.isBlank()) return;
        int amount = config.getInt("amount", 1);

        try {
            ItemStack stack = MythicBukkit.inst().getItemManager().getItemStack(itemId);
            if (stack != null) {
                stack.setAmount(amount);
                var leftover = player.getInventory().addItem(stack);
                if (!leftover.isEmpty()) {
                    for (ItemStack drop : leftover.values()) {
                        player.getWorld().dropItemNaturally(player.getLocation(), drop);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        String itemId = config.getString("item-id", "Unknown");
        int amount = config.getInt("amount", 1);
        try {
            ItemStack stack = MythicBukkit.inst().getItemManager().getItemStack(itemId);
            if (stack != null) {
                stack.setAmount(amount);
                return stack;
            }
        } catch (Exception ignored) {
        }
        return new ItemBuilder(Material.NETHER_STAR).name("<gold>MythicItem: " + itemId + "</gold>").build();
    }
}
