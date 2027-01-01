package net.danh.dungeon.hook.papi;

import java.util.List;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.database.TopCategory;
import net.danh.dungeon.database.TopRecord;
import net.danh.dungeon.database.TopStatRecord;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TopExpansion extends PlaceholderExpansion {

    private final Dungeon plugin;

    public TopExpansion(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return "dungeontop";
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
        // Format: <category>_<arenaId>_<rank>_<name|value>
        String[] parts = params.split("_");
        if (parts.length < 4) {
            return null;
        }

        TopCategory category = TopCategory.fromKey(parts[0]);
        if (category == null) {
            return null;
        }

        String type = parts[parts.length - 1].toLowerCase();
        int rank;
        try {
            rank = Integer.parseInt(parts[parts.length - 2]);
        } catch (NumberFormatException e) {
            return null;
        }
        if (rank < 1) {
            return "";
        }

        StringBuilder arenaBuilder = new StringBuilder();
        for (int i = 1; i < parts.length - 2; i++) {
            if (i > 1) {
                arenaBuilder.append('_');
            }
            arenaBuilder.append(parts[i]);
        }
        String arenaId = arenaBuilder.toString();
        String emptyText = plugin.getLanguageManager().getRawString("placeholder.top-empty", null, "---");

        if (category == TopCategory.FASTEST_TIME || category == TopCategory.PARTY_FASTEST_TIME) {
            List<TopRecord> list = (category == TopCategory.PARTY_FASTEST_TIME
                    ? plugin.getTopManager().getTopPartyRecords(arenaId, rank)
                    : plugin.getTopManager().getTopRecords(arenaId, rank)).getNow(List.of());
            if (rank > list.size()) {
                return emptyText;
            }
            TopRecord rec = list.get(rank - 1);
            return "name".equals(type) ? rec.playerNames() : TextUtil.formatTime(rec.clearTimeSeconds());
        } else {
            List<TopStatRecord> list = plugin.getTopManager().getTopStatRecords(arenaId, category, rank).getNow(List.of());
            if (rank > list.size()) {
                return emptyText;
            }
            TopStatRecord rec = list.get(rank - 1);
            return "name".equals(type) ? rec.playerName() : String.valueOf(rec.value());
        }
    }
}
