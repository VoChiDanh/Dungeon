package net.danh.dungeon.gui;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.reward.RewardRollManager;
import net.danh.dungeon.reward.RewardRollManager.PoolEntry;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.SoundUtil;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

public final class RouletteGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final RewardRollManager rollManager;
    private final List<PoolEntry> pool;
    private final int remainingSpins;
    private final Inventory inventory;
    private BukkitTask spinTask;

    public RouletteGUI(
            @NotNull Dungeon plugin,
            @NotNull Player player,
            @NotNull RewardRollManager rollManager,
            @NotNull List<PoolEntry> pool,
            int remainingSpins
    ) {
        this.plugin = plugin;
        this.player = player;
        this.rollManager = rollManager;
        this.pool = pool;
        this.remainingSpins = remainingSpins;
        String title = plugin.getConfigManager().getRawConfig().getString("roulette.title", "<gold><bold>Reward Spin</bold></gold>");
        this.inventory = Bukkit.createInventory(this, 27, TextUtil.parse(title));
        setupFrame();
    }

    private void setupFrame() {
        Material borderMat = Material.matchMaterial(
                plugin.getConfigManager().getRawConfig().getString("roulette.border-material", "BLACK_STAINED_GLASS_PANE"));
        if (borderMat == null) {
            borderMat = Material.BLACK_STAINED_GLASS_PANE;
        }
        Material pointerMat = Material.matchMaterial(
                plugin.getConfigManager().getRawConfig().getString("roulette.pointer-material", "HOPPER"));
        if (pointerMat == null) {
            pointerMat = Material.HOPPER;
        }

        ItemStack border = new ItemBuilder(borderMat).name(TextUtil.parse(" ")).build();
        ItemStack pointer = new ItemBuilder(pointerMat).name(TextUtil.parse("<yellow>▼</yellow>")).build();

        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, border);
            inventory.setItem(i + 18, border);
        }
        inventory.setItem(4, pointer);
        inventory.setItem(22, pointer);
    }

    public void open() {
        player.openInventory(inventory);
        startSpin();
    }

    private void startSpin() {
        List<PoolEntry> reel = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            PoolEntry rolled = rollManager.rollWeighted(pool);
            if (rolled != null) {
                reel.add(rolled);
            }
        }
        if (reel.isEmpty()) {
            player.closeInventory();
            return;
        }

        final int[] tickState = {0, 0}; // [frame, stepDelayCounter]
        this.spinTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || player.getOpenInventory().getTopInventory() != inventory) {
                if (spinTask != null) {
                    spinTask.cancel();
                }
                return;
            }
            int frame = tickState[0];
            int delay = frame < 20 ? 1 : (frame < 28 ? 2 : 4);
            tickState[1]++;
            if (tickState[1] < delay) {
                return;
            }
            tickState[1] = 0;

            for (int slot = 9; slot <= 17; slot++) {
                int idx = (frame + (slot - 9)) % reel.size();
                inventory.setItem(slot, rollManager.getDisplayIcon(reel.get(idx)));
            }
            SoundUtil.playSound(player, plugin.getConfigManager().getRawConfig().getString("roulette.sounds.tick", "block.note_block.hat"));
            tickState[0]++;

            if (tickState[0] >= 32) {
                if (spinTask != null) {
                    spinTask.cancel();
                }
                int winningIdx = (frame + 4) % reel.size();
                PoolEntry won = reel.get(winningIdx);
                rollManager.grantEntry(player, won);
                SoundUtil.playSound(player, plugin.getConfigManager().getRawConfig().getString("roulette.sounds.finish", "entity.player.levelup"));

                if (remainingSpins > 1) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (player.isOnline()) {
                            new RouletteGUI(plugin, player, rollManager, pool, remainingSpins - 1).open();
                        }
                    }, 30L);
                } else {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (player.isOnline() && player.getOpenInventory().getTopInventory() == inventory) {
                            player.closeInventory();
                        }
                    }, 40L);
                }
            }
        }, 2L, 2L);
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        event.setCancelled(true);
    }
}
