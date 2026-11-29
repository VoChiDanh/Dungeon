package net.danh.dungeon.provider.requirement;

import net.danh.dungeon.api.requirement.RequirementProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ItemRequirementProvider implements RequirementProvider {

    @Override
    @NotNull
    public String getId() {
        return "ITEM";
    }

    @Override
    public boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        String matStr = config.getString("material", "TRIPWIRE_HOOK");
        Material material = Material.matchMaterial(matStr);
        if (material == null) return true;

        int requiredAmount = config.getInt("amount", 1);
        int currentCount = 0;

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                currentCount += item.getAmount();
            }
        }
        return currentCount >= requiredAmount;
    }

    @Override
    public void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        if (!config.getBoolean("consume", true)) {
            return;
        }
        String matStr = config.getString("material", "TRIPWIRE_HOOK");
        Material material = Material.matchMaterial(matStr);
        if (material == null) return;

        int toRemove = config.getInt("amount", 1);
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                int take = Math.min(toRemove, item.getAmount());
                item.setAmount(item.getAmount() - take);
                toRemove -= take;
                if (toRemove <= 0) break;
            }
        }
    }

    @Override
    @NotNull
    public Component getFailureMessage(@NotNull ConfigurationSection config) {
        String msg = config.getString("failure-message", "<red>You do not have the required items to enter this Dungeon!</red>");
        return TextUtil.parse(msg);
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        String matStr = config.getString("material", "TRIPWIRE_HOOK");
        Material material = Material.matchMaterial(matStr);
        if (material == null) material = Material.TRIPWIRE_HOOK;
        int amount = config.getInt("amount", 1);
        return new ItemBuilder(material, amount).name("<gold>Required Item: " + material.name() + "</gold>").build();
    }
}
