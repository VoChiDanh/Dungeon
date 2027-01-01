package net.danh.dungeon.hook.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonExpansion extends PlaceholderExpansion {

    private final Dungeon plugin;

    public DungeonExpansion(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return "dungeon";
    }

    @Override
    @NotNull
    public String getAuthor() {
        return String.join(", ", plugin.getPluginMeta().getAuthors());
    }

    @Override
    @NotNull
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    @Nullable
    public String onRequest(@Nullable OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        if (params.startsWith("cooldown_")) {
            String arenaId = params.substring("cooldown_".length());
            long remaining = plugin.getCooldownManager().getRemainingCooldownSeconds(player.getUniqueId(), arenaId);
            if (remaining <= 0) {
                return plugin.getLanguageManager().getRawString("placeholder.cooldown-ready", null, "Ready");
            }
            return TextUtil.formatTime((int) remaining);
        }

        return switch (params.toLowerCase()) {
            case "lives" -> String.valueOf(plugin.getLivesManager().getLives(player.getUniqueId()));
            case "max_lives" -> String.valueOf(plugin.getLivesManager().getMaxLives(player.getUniqueId()));
            case "lives_regen_amount" -> String.valueOf(plugin.getLivesManager().getOrCreateCached(player.getUniqueId()).getRegenAmount());
            case "lives_regen_interval" -> String.valueOf(plugin.getLivesManager().getOrCreateCached(player.getUniqueId()).getRegenIntervalSeconds());
            case "lives_time_to_regen" -> TextUtil.formatTime((int) plugin.getLivesManager().getTimeToNextRegenSeconds(player.getUniqueId()));
            default -> null;
        };
    }
}
