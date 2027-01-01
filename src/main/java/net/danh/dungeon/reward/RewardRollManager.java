package net.danh.dungeon.reward;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.reward.RewardProvider;
import net.danh.dungeon.gui.RewardSessionGUI;
import net.danh.dungeon.gui.RouletteGUI;
import net.danh.dungeon.provider.action.ActionHelper;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RewardRollManager {

    private final Dungeon plugin;

    public RewardRollManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public record PoolEntry(
            @NotNull String id,
            @NotNull String type,
            @NotNull String value,
            double chance,
            @Nullable String displayName,
            @NotNull ConfigurationSection rawConfig
    ) {
    }

    public int resolveTierRolls(@NotNull ConfigurationSection rewardsSec, boolean isParty, int clearTimeSeconds) {
        ConfigurationSection tierSec = isParty
                ? rewardsSec.getConfigurationSection("party-tiers")
                : rewardsSec.getConfigurationSection("solo-tiers");
        if (tierSec == null) {
            tierSec = rewardsSec.getConfigurationSection("solo-tiers");
        }
        if (tierSec == null) {
            tierSec = rewardsSec.getConfigurationSection("tiers");
        }
        if (tierSec == null) {
            return 1;
        }

        TreeMap<Integer, Integer> tiers = new TreeMap<>();
        for (String key : tierSec.getKeys(false)) {
            try {
                int timeThreshold = Integer.parseInt(key);
                int rolls = Math.max(1, tierSec.getInt(key, 1));
                tiers.put(timeThreshold, rolls);
            } catch (NumberFormatException ignored) {
            }
        }
        for (Map.Entry<Integer, Integer> entry : tiers.entrySet()) {
            if (clearTimeSeconds <= entry.getKey()) {
                return entry.getValue();
            }
        }
        return tiers.isEmpty() ? 1 : tiers.lastEntry().getValue();
    }

    @NotNull
    public List<PoolEntry> loadPool(@NotNull ConfigurationSection rewardsSec) {
        List<PoolEntry> pool = new ArrayList<>();
        ConfigurationSection poolSec = rewardsSec.getConfigurationSection("pool");
        if (poolSec == null) {
            return pool;
        }
        for (String key : poolSec.getKeys(false)) {
            ConfigurationSection sec = poolSec.getConfigurationSection(key);
            if (sec == null) {
                continue;
            }
            String type = sec.getString("type", "ITEM").toUpperCase();
            String value = sec.getString("value", "");
            double chance = Math.max(0.1, sec.getDouble("chance", 10.0));
            String name = sec.getString("name");
            pool.add(new PoolEntry(key, type, value, chance, name, sec));
        }
        return pool;
    }

    @Nullable
    public PoolEntry rollWeighted(@NotNull List<PoolEntry> pool) {
        if (pool.isEmpty()) {
            return null;
        }
        double totalWeight = 0.0;
        for (PoolEntry entry : pool) {
            totalWeight += entry.chance();
        }
        if (totalWeight <= 0.0) {
            return pool.get(0);
        }
        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        double acc = 0.0;
        for (PoolEntry entry : pool) {
            acc += entry.chance();
            if (roll <= acc) {
                return entry;
            }
        }
        return pool.get(0);
    }

    public void deliverPoolRewards(@NotNull Player player, @NotNull ConfigurationSection rewardsSec, boolean isParty, int clearTimeSeconds) {
        List<PoolEntry> pool = loadPool(rewardsSec);
        if (pool.isEmpty()) {
            return;
        }
        int rolls = resolveTierRolls(rewardsSec, isParty, clearTimeSeconds);
        boolean useRoulette = plugin.getConfigManager().getRawConfig().getBoolean("roulette.enabled", true);

        if (useRoulette) {
            new RouletteGUI(plugin, player, this, pool, rolls).open();
        } else {
            new RewardSessionGUI(plugin, player, this, pool, rolls).open();
        }
    }

    public void grantEntry(@NotNull Player player, @NotNull PoolEntry entry) {
        if ("COMMAND".equalsIgnoreCase(entry.type())) {
            String cmd = entry.value().replace("%player%", player.getName());
            cmd = plugin.getPlaceholderAPIHook().parse(player, cmd);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            return;
        }
        if ("ITEM".equalsIgnoreCase(entry.type())) {
            ItemStack item = ActionHelper.parseItemData(plugin, entry.value());
            if (item != null) {
                player.getInventory().addItem(item).values()
                        .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
            }
            return;
        }
        RewardProvider provider = plugin.getRewardProviderRegistry().getProvider(entry.type()).orElse(null);
        if (provider != null) {
            YamlConfiguration temp = new YamlConfiguration();
            for (String k : entry.rawConfig().getKeys(false)) {
                temp.set(k, entry.rawConfig().get(k));
            }
            provider.giveReward(player, temp);
        }
    }

    @NotNull
    public ItemStack getDisplayIcon(@NotNull PoolEntry entry) {
        ItemStack base = null;
        if ("ITEM".equalsIgnoreCase(entry.type())) {
            base = ActionHelper.parseItemData(plugin, entry.value());
        } else {
            RewardProvider provider = plugin.getRewardProviderRegistry().getProvider(entry.type()).orElse(null);
            if (provider != null) {
                base = provider.getDisplayIcon(entry.rawConfig());
            }
        }
        if (base == null || base.getType().isAir()) {
            base = new ItemStack("COMMAND".equalsIgnoreCase(entry.type()) ? Material.PAPER : Material.CHEST);
        }
        if (entry.displayName() != null && !entry.displayName().isEmpty()) {
            return new ItemBuilder(base.clone())
                    .name(TextUtil.parse(entry.displayName()))
                    .build();
        }
        return base;
    }
}
