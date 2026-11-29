package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class RewardEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;

    public RewardEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("editor_rewards", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Rewards - <arena_id></bold></gold>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        ConfigurationSection rewardsSec = arena.getRewardsSection();
        if (rewardsSec != null) {
            ConfigurationSection vSec = rewardsSec.getConfigurationSection("vanilla_items");
            if (vSec != null) {
                List<?> list = vSec.getList("items");
                if (list != null) {
                    int slot = 0;
                    for (Object obj : list) {
                        if (obj instanceof ItemStack stack && slot < 45) {
                            inventory.setItem(slot++, stack.clone());
                        }
                    }
                }
            }
        }

        int itemSlot = plugin.getGuiManager().getSlot(config, "add-item-reward", 46);
        inventory.setItem(itemSlot, plugin.getGuiManager().getItem(config, "add-item-reward"));

        int cmdSlot = plugin.getGuiManager().getSlot(config, "add-command-reward", 47);
        inventory.setItem(cmdSlot, plugin.getGuiManager().getItem(config, "add-command-reward"));

        int expSlot = plugin.getGuiManager().getSlot(config, "add-exp-reward", 48);
        inventory.setItem(expSlot, plugin.getGuiManager().getItem(config, "add-exp-reward"));

        int vaultSlot = plugin.getGuiManager().getSlot(config, "add-vault-reward", 50);
        inventory.setItem(vaultSlot, plugin.getGuiManager().getItem(config, "add-vault-reward"));

        int mythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-reward", 51);
        inventory.setItem(mythicSlot, plugin.getGuiManager().getItem(config, "add-mythic-reward"));

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();

        if (slot >= 0 && slot < 45) {
            event.setCancelled(false);
            return;
        }

        event.setCancelled(true);

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        int itemSlot = plugin.getGuiManager().getSlot(config, "add-item-reward", 46);
        int cmdSlot = plugin.getGuiManager().getSlot(config, "add-command-reward", 47);
        int expSlot = plugin.getGuiManager().getSlot(config, "add-exp-reward", 48);
        int vaultSlot = plugin.getGuiManager().getSlot(config, "add-vault-reward", 50);
        int mythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-reward", 51);

        if (slot == backSlot) {
            saveItems();
            plugin.getArenaManager().saveArena(arena);
            new ArenaSettingsEditorGUI(plugin, player, arena).open();
            return;
        }

        if (slot == itemSlot) {
            ItemStack inHand = player.getInventory().getItemInMainHand();
            if (!inHand.getType().isAir()) {
                for (int i = 0; i < 45; i++) {
                    if (inventory.getItem(i) == null || inventory.getItem(i).getType().isAir()) {
                        inventory.setItem(i, inHand.clone());
                        break;
                    }
                }
                saveItems();
                plugin.getArenaManager().saveArena(arena);
            }
            return;
        }

        if (slot == cmdSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.reward-command", input -> {
                ensureRewardsSection();
                ConfigurationSection cs = arena.getRewardsSection().createSection("cmd_" + System.currentTimeMillis());
                cs.set("provider", "COMMAND");
                cs.set("command", input.trim());
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new RewardEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == expSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.reward-exp", input -> {
                try {
                    int exp = Integer.parseInt(input.trim());
                    ensureRewardsSection();
                    ConfigurationSection es = arena.getRewardsSection().createSection("exp");
                    es.set("provider", "EXP");
                    es.set("amount", exp);
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new RewardEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == vaultSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.reward-money", input -> {
                try {
                    double amt = Double.parseDouble(input.trim());
                    ensureRewardsSection();
                    ConfigurationSection vm = arena.getRewardsSection().createSection("vault_money");
                    vm.set("provider", "VAULT");
                    vm.set("amount", amt);
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new RewardEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == mythicSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.reward-mythic", input -> {
                ensureRewardsSection();
                ConfigurationSection ms = arena.getRewardsSection().createSection("mythic_" + System.currentTimeMillis());
                ms.set("provider", "MYTHIC_ITEM");
                ms.set("item_id", input.trim());
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new RewardEditorGUI(plugin, player, arena).open());
            });
        }
    }

    private void ensureRewardsSection() {
        if (arena.getRewardsSection() == null) {
            arena.setRewardsSection(new YamlConfiguration().createSection("rewards"));
        }
    }

    private void saveItems() {
        ensureRewardsSection();
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < 45; i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && !item.getType().isAir()) {
                items.add(item.clone());
            }
        }
        ConfigurationSection vSec = arena.getRewardsSection().createSection("vanilla_items");
        vSec.set("provider", "VANILLA_ITEM");
        vSec.set("items", items);
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
