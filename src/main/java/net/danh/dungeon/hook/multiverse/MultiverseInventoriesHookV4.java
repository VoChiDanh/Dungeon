package net.danh.dungeon.hook.multiverse;

import com.onarandombox.multiverseinventories.MultiverseInventories;
import com.onarandombox.multiverseinventories.WorldGroup;
import com.onarandombox.multiverseinventories.profile.WorldGroupManager;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class MultiverseInventoriesHookV4 {

    private MultiverseInventoriesHookV4() {
    }

    public static void addWorldToGroupsOf(@NotNull String originWorldName, @NotNull String dungeonWorldName) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("Multiverse-Inventories");
        if (!(plugin instanceof MultiverseInventories mvi)) {
            return;
        }
        WorldGroupManager groupManager = mvi.getGroupManager();
        if (groupManager == null) {
            return;
        }
        List<WorldGroup> groups = groupManager.getGroups();
        if (groups == null) {
            return;
        }
        for (WorldGroup group : groups) {
            if (group != null && group.containsWorld(originWorldName) && !group.containsWorld(dungeonWorldName)) {
                group.addWorld(dungeonWorldName);
                groupManager.updateGroup(group);
            }
        }
    }

    public static void removeWorldFromGroups(@NotNull String dungeonWorldName) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("Multiverse-Inventories");
        if (!(plugin instanceof MultiverseInventories mvi)) {
            return;
        }
        WorldGroupManager groupManager = mvi.getGroupManager();
        if (groupManager == null) {
            return;
        }
        List<WorldGroup> groups = groupManager.getGroups();
        if (groups == null) {
            return;
        }
        for (WorldGroup group : groups) {
            if (group != null && group.containsWorld(dungeonWorldName)) {
                group.removeWorld(dungeonWorldName);
                groupManager.updateGroup(group);
            }
        }
    }
}
