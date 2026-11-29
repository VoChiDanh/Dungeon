package net.danh.dungeon.hook.vault;

import net.danh.dungeon.api.requirement.RequirementProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class VaultRequirementProvider implements RequirementProvider {

    private final VaultHook vaultHook;

    public VaultRequirementProvider(@NotNull VaultHook vaultHook) {
        this.vaultHook = vaultHook;
    }

    @Override
    @NotNull
    public String getId() {
        return "MONEY";
    }

    @Override
    public boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        Economy eco = vaultHook.getEconomy();
        if (eco == null) return true;
        double amount = config.getDouble("amount", 0.0);
        return eco.has(player, amount);
    }

    @Override
    public void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        Economy eco = vaultHook.getEconomy();
        if (eco == null) return;
        double amount = config.getDouble("amount", 0.0);
        if (amount > 0) {
            eco.withdrawPlayer(player, amount);
        }
    }

    @Override
    @NotNull
    public Component getFailureMessage(@NotNull ConfigurationSection config) {
        double amount = config.getDouble("amount", 0.0);
        String msg = config.getString("failure-message", "<red>You need $" + amount + " to enter this Dungeon!</red>");
        return TextUtil.parse(msg);
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        double amount = config.getDouble("amount", 0.0);
        return new ItemBuilder(Material.GOLD_INGOT)
                .name("<yellow>Fee Required: $" + amount + "</yellow>")
                .build();
    }
}
