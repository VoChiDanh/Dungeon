package net.danh.dungeon.provider.reward;

import java.util.List;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class CommandRewardProvider implements RewardProvider {

    private Dungeon plugin;

    @Override
    @NotNull
    public String getId() {
        return "COMMAND";
    }

    @Override
    public void onRegister(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void giveReward(@NotNull Player player, @NotNull ConfigurationSection config) {
        String single = config.getString("command");
        if (single != null && !single.isBlank()) {
            executeCommand(player, single);
        }
        List<String> list = config.getStringList("commands");
        for (String cmd : list) {
            executeCommand(player, cmd);
        }
    }

    private void executeCommand(@NotNull Player player, @NotNull String cmd) {
        String formatted = cmd.replace("%player%", player.getName());
        if (plugin != null) {
            formatted = plugin.getPlaceholderAPIHook().parse(player, formatted);
        }
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formatted);
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        return new ItemBuilder(Material.COMMAND_BLOCK).name("<gold>Console Command Reward</gold>").build();
    }
}
