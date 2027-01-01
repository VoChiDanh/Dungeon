package net.danh.dungeon.hook.papi;

import me.clip.placeholderapi.PlaceholderAPI;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlaceholderAPIHook {

    private final Dungeon plugin;
    private final boolean enabled;
    private DungeonExpansion dungeonExpansion;
    private TopExpansion topExpansion;

    public PlaceholderAPIHook(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.enabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
        if (enabled) {
            registerExpansions();
            plugin.getComponentLogger().info(Component.text("Hooked into PlaceholderAPI successfully!"));
        }
    }

    private void registerExpansions() {
        this.dungeonExpansion = new DungeonExpansion(plugin);
        this.dungeonExpansion.register();
        this.topExpansion = new TopExpansion(plugin);
        this.topExpansion.register();
    }

    public void unregister() {
        if (dungeonExpansion != null) {
            dungeonExpansion.unregister();
        }
        if (topExpansion != null) {
            topExpansion.unregister();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    @NotNull
    public String parse(@Nullable OfflinePlayer player, @NotNull String text) {
        if (!enabled || player == null) {
            return text;
        }
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
