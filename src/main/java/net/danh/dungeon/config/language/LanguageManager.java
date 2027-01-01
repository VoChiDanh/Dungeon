package net.danh.dungeon.config.language;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LanguageManager {

    private static final List<String> DEFAULT_LANGS = List.of("en", "vi", "zh");
    private static final List<String> GUI_NAMES = List.of(
            "player_dungeon_list",
            "top_leaderboard",
            "loot_chest",
            "editor_arena_list",
            "editor_arena_settings",
            "editor_wave_list",
            "editor_wave_detail",
            "editor_mobs",
            "editor_mob_equipment",
            "editor_rewards",
            "editor_gates",
            "editor_requirements"
    );

    private final Dungeon plugin;
    private final Map<String, LanguageBundle> bundles = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerLanguageOverrides = new ConcurrentHashMap<>();

    private String defaultLanguage = "en";
    private boolean perPlayerLanguage = true;

    public LanguageManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        bundles.clear();
        this.defaultLanguage = plugin.getConfigManager().getDefaultLanguage().toLowerCase();
        this.perPlayerLanguage = plugin.getConfigManager().isPerPlayerLanguage();

        saveDefaultLanguageResources();
        loadAllLanguagesFromDisk();
    }

    private void saveDefaultLanguageResources() {
        for (String lang : DEFAULT_LANGS) {
            String msgResource = "languages/" + lang + "/messages.yml";
            File msgFile = new File(plugin.getDataFolder(), msgResource);
            if (!msgFile.exists()) {
                if (msgFile.getParentFile() != null) {
                    msgFile.getParentFile().mkdirs();
                }
                plugin.saveResource(msgResource, false);
            }

            for (String gui : GUI_NAMES) {
                String guiResource = "languages/" + lang + "/guis/" + gui + ".yml";
                File guiFile = new File(plugin.getDataFolder(), guiResource);
                if (!guiFile.exists() && plugin.getResource(guiResource) != null) {
                    if (guiFile.getParentFile() != null) {
                        guiFile.getParentFile().mkdirs();
                    }
                    plugin.saveResource(guiResource, false);
                }
            }
        }
    }

    private void loadAllLanguagesFromDisk() {
        File langDir = new File(plugin.getDataFolder(), "languages");
        if (!langDir.exists() && !langDir.mkdirs()) {
            return;
        }

        File[] subDirs = langDir.listFiles(File::isDirectory);
        if (subDirs == null) {
            return;
        }

        for (File subDir : subDirs) {
            String langCode = subDir.getName().toLowerCase();
            loadLanguageFolder(langCode, subDir);
        }
    }

    private void loadLanguageFolder(@NotNull String langCode, @NotNull File dir) {
        File msgFile = new File(dir, "messages.yml");
        FileConfiguration msgConfig;
        if (msgFile.exists()) {
            msgConfig = YamlConfiguration.loadConfiguration(msgFile);
        } else {
            msgConfig = new YamlConfiguration();
        }

        Map<String, FileConfiguration> guiConfigs = new ConcurrentHashMap<>();
        File guisDir = new File(dir, "guis");
        if (guisDir.exists() && guisDir.isDirectory()) {
            File[] files = guisDir.listFiles((d, name) -> name.endsWith(".yml"));
            if (files != null) {
                for (File f : files) {
                    String baseName = f.getName().substring(0, f.getName().length() - 4).toLowerCase();
                    FileConfiguration guiConfig = YamlConfiguration.loadConfiguration(f);
                    guiConfigs.put(baseName, guiConfig);
                }
            }
        }

        LanguageBundle bundle = new LanguageBundle(langCode, msgConfig, guiConfigs);
        bundles.put(langCode, bundle);
    }

    @NotNull
    public String getLanguageCode(@Nullable CommandSender sender) {
        if (!(sender instanceof Player player)) {
            return defaultLanguage;
        }

        String override = playerLanguageOverrides.get(player.getUniqueId());
        if (override != null && bundles.containsKey(override)) {
            return override;
        }

        if (!perPlayerLanguage) {
            return defaultLanguage;
        }

        try {
            String clientLang = player.locale().getLanguage().toLowerCase();
            if (bundles.containsKey(clientLang)) {
                return clientLang;
            }
        } catch (Throwable ignored) {
        }

        return defaultLanguage;
    }

    public void setPlayerLanguageOverride(@NotNull UUID uuid, @Nullable String langCode) {
        if (langCode == null || langCode.equalsIgnoreCase("auto")) {
            playerLanguageOverrides.remove(uuid);
        } else {
            playerLanguageOverrides.put(uuid, langCode.toLowerCase());
        }
    }

    @NotNull
    public LanguageBundle getBundle(@Nullable CommandSender sender) {
        String code = getLanguageCode(sender);
        LanguageBundle bundle = bundles.get(code);
        if (bundle == null) {
            bundle = bundles.get(defaultLanguage);
        }
        if (bundle == null && !bundles.isEmpty()) {
            bundle = bundles.values().iterator().next();
        }
        if (bundle == null) {
            return new LanguageBundle("en", new YamlConfiguration(), Map.of());
        }
        return bundle;
    }

    @NotNull
    public Component getMessage(@NotNull String path, @Nullable CommandSender sender) {
        return getMessage(path, sender, Map.of());
    }

    @NotNull
    public Component getMessage(@NotNull String path, @Nullable CommandSender sender, @NotNull Map<String, String> placeholders) {
        LanguageBundle bundle = getBundle(sender);
        if (bundle.hasMessage(path)) {
            return bundle.getMessage(path, placeholders);
        }
        LanguageBundle fallback = bundles.get(defaultLanguage);
        if (fallback != null && fallback.hasMessage(path)) {
            return fallback.getMessage(path, placeholders);
        }
        return bundle.getMessage(path, placeholders);
    }

    @NotNull
    public List<Component> getMessageList(@NotNull String path, @Nullable CommandSender sender) {
        return getMessageList(path, sender, Map.of());
    }

    @NotNull
    public List<Component> getMessageList(@NotNull String path, @Nullable CommandSender sender, @NotNull Map<String, String> placeholders) {
        LanguageBundle bundle = getBundle(sender);
        List<Component> list = bundle.getMessageList(path, placeholders);
        if (!list.isEmpty()) {
            return list;
        }
        LanguageBundle fallback = bundles.get(defaultLanguage);
        if (fallback != null) {
            List<Component> fbList = fallback.getMessageList(path, placeholders);
            if (!fbList.isEmpty()) {
                return fbList;
            }
        }
        return list;
    }

    @NotNull
    public String getRawString(@NotNull String path, @Nullable CommandSender sender, @NotNull String defaultValue) {
        LanguageBundle bundle = getBundle(sender);
        if (bundle.hasMessage(path)) {
            return bundle.getRawString(path, defaultValue);
        }
        LanguageBundle fallback = bundles.get(defaultLanguage);
        if (fallback != null && fallback.hasMessage(path)) {
            return fallback.getRawString(path, defaultValue);
        }
        return defaultValue;
    }

    public void sendMessage(@NotNull CommandSender sender, @NotNull String path) {
        sendMessage(sender, path, Map.of());
    }

    public void sendMessage(@NotNull CommandSender sender, @NotNull String path, @NotNull Map<String, String> placeholders) {
        Component comp = getMessage(path, sender, placeholders);
        if (comp != Component.empty()) {
            sender.sendMessage(comp);
        }
    }

    @Nullable
    public FileConfiguration getGUIConfig(@NotNull String guiName, @Nullable CommandSender sender) {
        LanguageBundle bundle = getBundle(sender);
        FileConfiguration config = bundle.getGUIConfig(guiName);
        if (config != null) {
            return config;
        }
        LanguageBundle fallback = bundles.get(defaultLanguage);
        if (fallback != null) {
            return fallback.getGUIConfig(guiName);
        }
        return null;
    }

    @NotNull
    public String getDefaultLanguage() {
        return defaultLanguage;
    }

    public boolean isPerPlayerLanguage() {
        return perPlayerLanguage;
    }

    @NotNull
    public Map<String, LanguageBundle> getBundles() {
        return Collections.unmodifiableMap(bundles);
    }
}
