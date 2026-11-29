package net.danh.dungeon.gui.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class RequirementEditorGUI implements CustomGUI {

    private final Dungeon plugin;
    private final Player player;
    private final DungeonArena arena;
    private final Inventory inventory;
    private final FileConfiguration config;
    private final List<String> reqKeys = new ArrayList<>();

    public RequirementEditorGUI(@NotNull Dungeon plugin, @NotNull Player player, @NotNull DungeonArena arena) {
        this.plugin = plugin;
        this.player = player;
        this.arena = arena;
        this.config = plugin.getGuiManager().getGUIConfig("editor_requirements", player);
        int size = plugin.getGuiManager().getSize(config, 54);
        Component title = plugin.getGuiManager().getTitle(config, "<gold><bold>Requirements - <arena_id></bold></gold>", Map.of("arena_id", arena.getId()));
        this.inventory = Bukkit.createInventory(this, size, title);
        populate();
    }

    private void populate() {
        inventory.clear();
        reqKeys.clear();
        plugin.getGuiManager().fillBorder(inventory, config);

        ConfigurationSection reqSec = arena.getRequirementsSection();
        if (reqSec != null) {
            int slot = 0;
            for (String key : reqSec.getKeys(false)) {
                if (slot >= 45) break;
                reqKeys.add(key);
                ConfigurationSection sub = reqSec.getConfigurationSection(key);
                String provider = sub != null ? sub.getString("provider", "UNKNOWN") : "UNKNOWN";
                String val = sub != null ? String.valueOf(sub.get("amount", sub.get("permission", sub.get("material", "N/A")))) : "N/A";

                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("arena_id", arena.getId());
                placeholders.put("req_id", key);
                placeholders.put("provider", provider);
                placeholders.put("value", val);

                String nameFormat = config != null ? config.getString("requirement-format.name", "<yellow><bold><req_id></bold></yellow>") : "<yellow><bold><req_id></bold></yellow>";
                Component nameComp = TextUtil.parse(nameFormat, placeholders);

                List<Component> lore = new ArrayList<>();
                if (config != null) {
                    for (String line : config.getStringList("requirement-format.lore")) {
                        lore.add(TextUtil.parse(line, placeholders));
                    }
                }

                Material mat = Material.PAPER;
                if (provider.contains("ITEM")) mat = Material.TRIPWIRE_HOOK;
                else if (provider.contains("MONEY") || provider.contains("VAULT")) mat = Material.GOLD_INGOT;
                else if (provider.contains("LEVEL")) mat = Material.EXPERIENCE_BOTTLE;
                else if (provider.contains("MYTHIC")) mat = Material.NETHER_STAR;

                ItemStack icon = new ItemBuilder(mat)
                        .name(nameComp)
                        .loreComponents(lore)
                        .build();

                inventory.setItem(slot++, icon);
            }
        }

        int lvlSlot = plugin.getGuiManager().getSlot(config, "add-level-req", 46);
        inventory.setItem(lvlSlot, plugin.getGuiManager().getItem(config, "add-level-req"));

        int permSlot = plugin.getGuiManager().getSlot(config, "add-perm-req", 47);
        inventory.setItem(permSlot, plugin.getGuiManager().getItem(config, "add-perm-req"));

        int moneySlot = plugin.getGuiManager().getSlot(config, "add-money-req", 48);
        inventory.setItem(moneySlot, plugin.getGuiManager().getItem(config, "add-money-req"));

        int itemSlot = plugin.getGuiManager().getSlot(config, "add-item-req", 50);
        inventory.setItem(itemSlot, plugin.getGuiManager().getItem(config, "add-item-req"));

        int mythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-req", 51);
        inventory.setItem(mythicSlot, plugin.getGuiManager().getItem(config, "add-mythic-req"));

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        inventory.setItem(backSlot, plugin.getGuiManager().getItem(config, "back-button"));
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getSlot();
        ClickType click = event.getClick();

        int backSlot = plugin.getGuiManager().getSlot(config, "back-button", 45);
        int lvlSlot = plugin.getGuiManager().getSlot(config, "add-level-req", 46);
        int permSlot = plugin.getGuiManager().getSlot(config, "add-perm-req", 47);
        int moneySlot = plugin.getGuiManager().getSlot(config, "add-money-req", 48);
        int itemSlot = plugin.getGuiManager().getSlot(config, "add-item-req", 50);
        int mythicSlot = plugin.getGuiManager().getSlot(config, "add-mythic-req", 51);

        if (slot == backSlot) {
            new ArenaSettingsEditorGUI(plugin, player, arena).open();
            return;
        }

        ensureRequirementsSection();
        ConfigurationSection reqSec = arena.getRequirementsSection();

        if (slot == lvlSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.req-level", input -> {
                try {
                    int lvl = Integer.parseInt(input.trim());
                    ConfigurationSection sub = reqSec.createSection("level_req");
                    sub.set("provider", "LEVEL");
                    sub.set("level", lvl);
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new RequirementEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == permSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.req-permission", input -> {
                ConfigurationSection sub = reqSec.createSection("perm_" + System.currentTimeMillis());
                sub.set("provider", "PERMISSION");
                sub.set("permission", input.trim());
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new RequirementEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == moneySlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.req-money", input -> {
                try {
                    double money = Double.parseDouble(input.trim());
                    ConfigurationSection sub = reqSec.createSection("entry_fee");
                    sub.set("provider", "MONEY");
                    sub.set("amount", money);
                    plugin.getArenaManager().saveArena(arena);
                } catch (NumberFormatException e) {
                    plugin.getLanguageManager().sendMessage(player, "general.invalid-number");
                }
                Bukkit.getScheduler().runTask(plugin, () -> new RequirementEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot == itemSlot) {
            ItemStack inHand = player.getInventory().getItemInMainHand();
            if (!inHand.getType().isAir()) {
                ConfigurationSection sub = reqSec.createSection("key_item_" + System.currentTimeMillis());
                sub.set("provider", "ITEM");
                sub.set("material", inHand.getType().name());
                sub.set("amount", inHand.getAmount());
                sub.set("consume", true);
                plugin.getArenaManager().saveArena(arena);
                populate();
            }
            return;
        }

        if (slot == mythicSlot) {
            plugin.getEditorManager().requestChatInput(player, "editor.prompts.reward-mythic", input -> {
                ConfigurationSection sub = reqSec.createSection("mythic_key_" + System.currentTimeMillis());
                sub.set("provider", "MYTHIC_ITEM");
                sub.set("item_id", input.trim());
                sub.set("amount", 1);
                sub.set("consume", true);
                plugin.getArenaManager().saveArena(arena);
                Bukkit.getScheduler().runTask(plugin, () -> new RequirementEditorGUI(plugin, player, arena).open());
            });
            return;
        }

        if (slot >= 0 && slot < reqKeys.size()) {
            if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                String keyToRemove = reqKeys.get(slot);
                reqSec.set(keyToRemove, null);
                plugin.getArenaManager().saveArena(arena);
                populate();
            }
        }
    }

    private void ensureRequirementsSection() {
        if (arena.getRequirementsSection() == null) {
            arena.setRequirementsSection(new YamlConfiguration().createSection("requirements"));
        }
    }

    @Override
    @NotNull
    public Inventory getInventory() {
        return inventory;
    }
}
