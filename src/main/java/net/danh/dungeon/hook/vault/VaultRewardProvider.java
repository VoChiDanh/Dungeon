package net.danh.dungeon.hook.vault;

import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class VaultRewardProvider implements RewardProvider {

    private final VaultHook vaultHook;

    public VaultRewardProvider(@NotNull VaultHook vaultHook) {
        this.vaultHook = vaultHook;
    }

    @Override
    @NotNull
    public String getId() {
        return "VAULT";
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        Economy eco = vaultHook.getEconomy();
        if (eco == null) return;
        double amount = config.getDouble("amount", 0.0);
        if (amount > 0) {
            eco.depositPlayer(player, amount);
        }
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        double amount = config.getDouble("amount", 0.0);
        return new ItemBuilder(Material.GOLD_NUGGET)
                .name("<gold>Money Reward: $" + amount + "</gold>")
                .build();
    }
}
