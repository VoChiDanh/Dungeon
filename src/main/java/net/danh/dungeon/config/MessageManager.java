package net.danh.dungeon.config;

import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.config.language.LanguageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MessageManager {

    private final Dungeon plugin;

    public MessageManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.getLanguageManager().reload();
    }

    @NotNull
    public String getPrefix() {
        return plugin.getLanguageManager().getBundle(null).getPrefix();
    }

    @NotNull
    public Component getComponent(@NotNull String path) {
        return plugin.getLanguageManager().getMessage(path, null);
    }

    @NotNull
    public Component getComponent(@NotNull String path, @NotNull Map<String, String> placeholders) {
        return plugin.getLanguageManager().getMessage(path, null, placeholders);
    }

    @NotNull
    public Component getComponent(@NotNull String path, @Nullable CommandSender sender, @NotNull Map<String, String> placeholders) {
        return plugin.getLanguageManager().getMessage(path, sender, placeholders);
    }

    @NotNull
    public String getRawString(@NotNull String path) {
        return plugin.getLanguageManager().getRawString(path, null, "");
    }

    @NotNull
    public List<Component> getComponentList(@NotNull String path) {
        return plugin.getLanguageManager().getMessageList(path, null);
    }

    @NotNull
    public List<Component> getComponentList(@NotNull String path, @NotNull Map<String, String> placeholders) {
        return plugin.getLanguageManager().getMessageList(path, null, placeholders);
    }

    @NotNull
    public List<Component> getComponentList(@NotNull String path, @Nullable CommandSender sender, @NotNull Map<String, String> placeholders) {
        return plugin.getLanguageManager().getMessageList(path, sender, placeholders);
    }

    public void sendMessage(@NotNull CommandSender sender, @NotNull String path) {
        plugin.getLanguageManager().sendMessage(sender, path);
    }

    public void sendMessage(@NotNull CommandSender sender, @NotNull String path, @NotNull Map<String, String> placeholders) {
        plugin.getLanguageManager().sendMessage(sender, path, placeholders);
    }

    public void sendTitle(@NotNull Player player, @NotNull String titlePath, @NotNull String subtitlePath, @NotNull Map<String, String> placeholders) {
        Component title = plugin.getLanguageManager().getMessage(titlePath, player, placeholders);
        Component subtitle = plugin.getLanguageManager().getMessage(subtitlePath, player, placeholders);
        player.showTitle(Title.title(title, subtitle));
    }
}
