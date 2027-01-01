package net.danh.dungeon.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.reward.RewardRollManager;
import net.danh.dungeon.reward.RewardRollManager.PoolEntry;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.SoundUtil;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class RewardSessionGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final RewardRollManager rollManager;
    private final List<PoolEntry> pool;
    private final Inventory inventory;
    private int remainingChests;
    private final List<Integer> chestSlots = List.of(11, 13, 15);

    public RewardSessionGUI(
            @NotNull Dungeon plugin,
            @NotNull Player player,
            @NotNull RewardRollManager rollManager,
            @NotNull List<PoolEntry> pool,
            int remainingChests
    ) {
        this.plugin = plugin;
        this.player = player;
        this.rollManager = rollManager;
        this.pool = pool;
        this.remainingChests = Math.max(1, remainingChests);
        String title = plugin.getConfigManager().getRawConfig().getString("reward-gui.title", "<gold><bold>Dungeon Rewards</bold></gold>");
        this.inventory = Bukkit.createInventory(this, 27, TextUtil.parse(title));
        populate();
    }

    private void populate() {
        inventory.clear();
        ItemStack border = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name(TextUtil.parse(" ")).build();
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, border);
        }

        ConfigurationSection sec = plugin.getConfigManager().getRawConfig().getConfigurationSection("reward-gui.chest-icon");
        String name = sec != null ? sec.getString("name", "<gold><bold>Mystery Chest</bold></gold>") : "<gold><bold>Mystery Chest</bold></gold>";
        List<String> lore = sec != null ? sec.getStringList("lore") : List.of("<gray>Click to claim (<yellow><remaining></yellow> left)</gray>");
        List<String> replacedLore = new ArrayList<>();
        for (String line : lore) {
            replacedLore.add(TextUtil.replace(line, Map.of("remaining", String.valueOf(remainingChests))));
        }

        ItemStack chest = new ItemBuilder(Material.ENDER_CHEST)
                .name(TextUtil.parse(name))
                .lore(replacedLore)
                .build();

        int displayCount = Math.min(chestSlots.size(), remainingChests);
        for (int i = 0; i < displayCount; i++) {
            inventory.setItem(chestSlots.get(i), chest);
        }
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
        if (remainingChests <= 0) {
            player.closeInventory();
            return;
        }
        int slot = event.getRawSlot();
        if (!chestSlots.contains(slot) || event.getCurrentItem() == null || event.getCurrentItem().getType() != Material.ENDER_CHEST) {
            return;
        }

        PoolEntry won = rollManager.rollWeighted(pool);
        if (won != null) {
            rollManager.grantEntry(player, won);
            SoundUtil.playSound(player, plugin.getConfigManager().getRawConfig().getString("reward-gui.claim-sound", "entity.player.levelup"));
        }
        remainingChests--;
        if (remainingChests <= 0) {
            player.closeInventory();
        } else {
            populate();
        }
    }

    @Override
    public void handleClose(@NotNull InventoryCloseEvent event) {
        while (remainingChests > 0) {
            remainingChests--;
            PoolEntry won = rollManager.rollWeighted(pool);
            if (won != null && player.isOnline()) {
                rollManager.grantEntry(player, won);
            }
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
