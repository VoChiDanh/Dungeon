package net.danh.dungeon.hook.mythic;

import io.lumine.mythic.bukkit.MythicBukkit;
import net.danh.dungeon.api.requirement.RequirementProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class MythicItemRequirementProvider implements RequirementProvider {

    @Override
    @NotNull
    public String getId() {
        return "MYTHIC_ITEM";
    }

    @Override
    public boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        String itemId = config.getString("item-id");
        if (itemId == null || itemId.isBlank()) return true;
        int required = config.getInt("amount", 1);
        int count = 0;

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null) {
                String id = MythicBukkit.inst().getItemManager().getMythicTypeFromItem(item);
                if (itemId.equalsIgnoreCase(id)) {
                    count += item.getAmount();
                }
            }
        }
        return count >= required;
    }

    @Override
    public void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        if (!config.getBoolean("consume", true)) return;
        String itemId = config.getString("item-id");
        if (itemId == null || itemId.isBlank()) return;
        int toRemove = config.getInt("amount", 1);

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null) {
                String id = MythicBukkit.inst().getItemManager().getMythicTypeFromItem(item);
                if (itemId.equalsIgnoreCase(id)) {
                    int take = Math.min(toRemove, item.getAmount());
                    item.setAmount(item.getAmount() - take);
                    toRemove -= take;
                    if (toRemove <= 0) break;
                }
            }
        }
    }

    @Override
    @NotNull
    public Component getFailureMessage(@NotNull ConfigurationSection config) {
        String itemId = config.getString("item-id", "");
        int required = config.getInt("amount", 1);
        String msg = config.getString("failure-message", "<red>You need " + required + "x MythicItem [" + itemId + "] to enter this Dungeon!</red>");
        return TextUtil.parse(msg);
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
        return new ItemBuilder(Material.TRIPWIRE_HOOK).name("<gold>Mythic Key: " + itemId + "</gold>").build();
    }
}
