package net.danh.dungeon.hook.papi;

import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.requirement.RequirementProvider;
import net.danh.dungeon.util.ItemBuilder;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class PlaceholderRequirementProvider implements RequirementProvider {

    private final Dungeon plugin;

    public PlaceholderRequirementProvider(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "PLACEHOLDER";
    }

    @Override
    public boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        String check = config.getString("check", "");
        if (check.isEmpty()) {
            return true;
        }
        String[] parts = check.split(";", 3);
        if (parts.length < 3) {
            return false;
        }
        String leftRaw = plugin.getPlaceholderAPIHook().parse(player, parts[0].trim());
        String operator = parts[1].trim();
        String rightRaw = plugin.getPlaceholderAPIHook().parse(player, parts[2].trim());

        try {
            double leftNum = Double.parseDouble(leftRaw);
            double rightNum = Double.parseDouble(rightRaw);
            return switch (operator) {
                case ">=" -> leftNum >= rightNum;
                case "<=" -> leftNum <= rightNum;
                case ">" -> leftNum > rightNum;
                case "<" -> leftNum < rightNum;
                case "==" -> Double.compare(leftNum, rightNum) == 0;
                case "!=" -> Double.compare(leftNum, rightNum) != 0;
                default -> false;
            };
        } catch (NumberFormatException ignored) {
            return switch (operator.toLowerCase()) {
                case "==", "equals" -> leftRaw.equalsIgnoreCase(rightRaw);
                case "!=" -> !leftRaw.equalsIgnoreCase(rightRaw);
                case "contains" -> leftRaw.toLowerCase().contains(rightRaw.toLowerCase());
                default -> false;
            };
        }
    }

    @Override
    public void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        // Placeholder condition is non-consumable
    }

    @Override
    @NotNull
    public Component getFailureMessage(@NotNull ConfigurationSection config) {
        String custom = config.getString("message");
        if (custom != null && !custom.isEmpty()) {
            return TextUtil.parse(custom);
        }
        String check = config.getString("check", "");
        return plugin.getLanguageManager().getMessage("requirement.placeholder-missing", null,
                Map.of("check", check));
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        String rawMat = config.getString("icon", "NAME_TAG");
        Material mat = Material.matchMaterial(rawMat);
        if (mat == null) {
            mat = Material.NAME_TAG;
        }
        String check = config.getString("check", "");
        return new ItemBuilder(mat)
                .name(TextUtil.parse("<yellow>" + check + "</yellow>"))
                .build();
    }
}
