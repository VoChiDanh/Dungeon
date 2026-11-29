package net.danh.dungeon.config;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

public final class ConfigFile {

    private final Dungeon plugin;
    private final String fileName;
    private final File file;
    private FileConfiguration config;

    public ConfigFile(@NotNull Dungeon plugin, @NotNull String fileName) {
        this.plugin = plugin;
        this.fileName = fileName;
        this.file = new File(plugin.getDataFolder(), fileName);
        saveDefault();
        reload();
    }

    public void saveDefault() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            plugin.saveResource(fileName, false);
        }
    }

    public void reload() {
        saveDefault();
        this.config = YamlConfiguration.loadConfiguration(file);
        InputStream defConfigStream = plugin.getResource(fileName);
        if (defConfigStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream, StandardCharsets.UTF_8));
            this.config.setDefaults(defConfig);
            this.config.options().copyDefaults(true);
            save();
        }
    }

    public void save() {
        if (config == null || file == null) {
            return;
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getComponentLogger().error(Component.text("Could not save config file: " + fileName), e);
        }
    }

    @NotNull
    public FileConfiguration getConfig() {
        if (config == null) {
            reload();
        }
        return config;
    }

    @NotNull
    public File getFile() {
        return file;
    }
}
