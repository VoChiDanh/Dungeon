package net.danh.dungeon.hook.multiverse;

import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class MultiverseInventoriesHook {

    private MultiverseInventoriesHook() {
    }

    public static boolean isEnabled() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("Multiverse-Inventories");
        return plugin != null && plugin.isEnabled();
    }

    private static boolean isV5() {
        try {
            Class.forName("org.mvplugins.multiverse.inventories.MultiverseInventoriesApi");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void addWorldToGroupsOf(@NotNull Dungeon dungeon, @NotNull String originWorldName, @NotNull String dungeonWorldName) {
        if (!isEnabled()) {
            return;
        }
        try {
            if (isV5()) {
                MultiverseInventoriesHookV5.addWorldToGroupsOf(originWorldName, dungeonWorldName);
            } else {
                MultiverseInventoriesHookV4.addWorldToGroupsOf(originWorldName, dungeonWorldName);
            }
        } catch (Exception e) {
            dungeon.getComponentLogger().warn(Component.text("Failed to add world to Multiverse-Inventories: " + e.getMessage()));
        }
    }

    public static void removeWorldFromGroups(@NotNull Dungeon dungeon, @NotNull String dungeonWorldName) {
        if (!isEnabled()) {
            return;
        }
        try {
            if (isV5()) {
                MultiverseInventoriesHookV5.removeWorldFromGroups(dungeonWorldName);
            } else {
                MultiverseInventoriesHookV4.removeWorldFromGroups(dungeonWorldName);
            }
        } catch (Exception e) {
            dungeon.getComponentLogger().warn(Component.text("Failed to remove world from Multiverse-Inventories: " + e.getMessage()));
        }
    }
}
