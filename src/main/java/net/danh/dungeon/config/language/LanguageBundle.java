package net.danh.dungeon.config.language;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LanguageBundle {

    private final String langCode;
    private final FileConfiguration messagesConfig;
    private final Map<String, FileConfiguration> guiConfigs = new ConcurrentHashMap<>();
    private final String prefix;

    public LanguageBundle(@NotNull String langCode, @NotNull FileConfiguration messagesConfig, @NotNull Map<String, FileConfiguration> guiConfigs) {
        this.langCode = langCode;
        this.messagesConfig = messagesConfig;
        this.guiConfigs.putAll(guiConfigs);
        this.prefix = messagesConfig.getString("prefix", "<gradient:#ffaa00:#ff5555>[Dungeon]</gradient> ");
    }

    @NotNull
    public String getLangCode() {
        return langCode;
    }

    @NotNull
    public String getPrefix() {
        return prefix;
    }

    @NotNull
    public FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }

    @Nullable
    public FileConfiguration getGUIConfig(@NotNull String guiName) {
        return guiConfigs.get(guiName.toLowerCase());
    }

    @NotNull
    public Map<String, FileConfiguration> getAllGUIConfigs() {
        return Collections.unmodifiableMap(guiConfigs);
    }

    public boolean hasMessage(@NotNull String path) {
        return messagesConfig.contains(path);
    }

    @NotNull
    public Component getMessage(@NotNull String path) {
        return getMessage(path, Map.of());
    }

    @NotNull
    public Component getMessage(@NotNull String path, @NotNull Map<String, String> placeholders) {
        String raw = messagesConfig.getString(path);
        if (raw == null || raw.isBlank()) {
            return Component.empty();
        }
        raw = raw.replace("<prefix>", prefix);
        return TextUtil.parse(raw, placeholders);
    }

    @NotNull
    public String getRawString(@NotNull String path, @NotNull String defaultValue) {
        return messagesConfig.getString(path, defaultValue);
    }

    @NotNull
    public List<Component> getMessageList(@NotNull String path) {
        return getMessageList(path, Map.of());
    }

    @NotNull
    public List<Component> getMessageList(@NotNull String path, @NotNull Map<String, String> placeholders) {
        List<String> rawList = messagesConfig.getStringList(path);
        if (rawList.isEmpty()) {
            return List.of();
        }
        List<Component> result = new ArrayList<>();
        for (String raw : rawList) {
            raw = raw.replace("<prefix>", prefix);
            result.add(TextUtil.parse(raw, placeholders));
        }
        return Collections.unmodifiableList(result);
    }
}
