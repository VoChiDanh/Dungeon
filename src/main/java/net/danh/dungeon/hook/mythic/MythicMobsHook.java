package net.danh.dungeon.hook.mythic;

import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public final class MythicMobsHook {

    private final Dungeon plugin;
    private boolean hooked = false;

    public MythicMobsHook(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        init();
    }

    private void init() {
        if (Bukkit.getPluginManager().getPlugin("MythicMobs") == null) {
            return;
        }
        try {
            plugin.getMobProviderRegistry().register(new MythicMobProvider(plugin));
            plugin.getRewardProviderRegistry().register(new MythicItemRewardProvider());
            plugin.getRequirementRegistry().register(new MythicItemRequirementProvider());
            this.hooked = true;
            plugin.getComponentLogger().info(Component.text("Successfully hooked into MythicMobs! Registered Mob, Reward and Requirement providers."));
        } catch (Throwable e) {
            plugin.getComponentLogger().warn(Component.text("Failed to hook into MythicMobs: " + e.getMessage()));
        }
    }

    public boolean isHooked() {
        return hooked;
    }
}
