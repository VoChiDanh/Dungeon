package net.danh.dungeon.hook.multiverse;

import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.mvplugins.multiverse.inventories.MultiverseInventoriesApi;
import org.mvplugins.multiverse.inventories.profile.group.WorldGroup;
import org.mvplugins.multiverse.inventories.profile.group.WorldGroupManager;

public final class MultiverseInventoriesHookV5 {

    private MultiverseInventoriesHookV5() {
    }

    public static void addWorldToGroupsOf(@NotNull String originWorldName, @NotNull String dungeonWorldName) {
        WorldGroupManager groupManager = MultiverseInventoriesApi.get().getWorldGroupManager();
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
        WorldGroupManager groupManager = MultiverseInventoriesApi.get().getWorldGroupManager();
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
