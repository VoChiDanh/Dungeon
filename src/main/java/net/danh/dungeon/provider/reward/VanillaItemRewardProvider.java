package net.danh.dungeon.provider.reward;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class VanillaItemRewardProvider implements RewardProvider {

    @Override
    @NotNull
    public String getId() {
        return "VANILLA_ITEM";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        List<ItemStack> items = extractItems(config);
        for (ItemStack item : items) {
            var leftover = player.getInventory().addItem(item.clone());
            if (!leftover.isEmpty()) {
                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        List<ItemStack> items = extractItems(config);
        if (!items.isEmpty()) {
            return items.get(0).clone();
        }
        return new ItemBuilder(Material.CHEST).name("<gold>Item Reward</gold>").build();
    }

    @NotNull
    private List<ItemStack> extractItems(@NotNull ConfigurationSection config) {
        List<?> raw = config.getList("items");
        List<ItemStack> items = new ArrayList<>();
        if (raw != null) {
            for (Object obj : raw) {
                if (obj instanceof ItemStack stack) {
                    items.add(stack);
                }
            }
        }
        return items;
    }
}
