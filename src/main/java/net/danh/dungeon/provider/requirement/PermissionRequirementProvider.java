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

public final class PermissionRequirementProvider implements RequirementProvider {

    @Override
    @NotNull
    public String getId() {
        return "PERMISSION";
    }

    @Override
    public boolean hasRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        String perm = config.getString("permission");
        if (perm == null || perm.isBlank()) return true;
        return player.hasPermission(perm);
    }

    @Override
    public void consumeRequirement(@NotNull Player player, @NotNull ConfigurationSection config) {
        // Permissions are not consumed
    }

    @Override
    @NotNull
    public Component getFailureMessage(@NotNull ConfigurationSection config) {
        String msg = config.getString("failure-message", "<red>You do not have permission to enter this Dungeon!</red>");
        return TextUtil.parse(msg);
    }

    @Override
    @NotNull
    public ItemStack getDisplayIcon(@NotNull ConfigurationSection config) {
        String perm = config.getString("permission", "dungeon.use");
        return new ItemBuilder(Material.PAPER).name("<yellow>Required Permission: " + perm + "</yellow>").build();
    }
}
