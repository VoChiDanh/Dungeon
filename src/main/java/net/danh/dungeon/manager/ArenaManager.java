package net.danh.dungeon.manager;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonArena;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

public final class ArenaManager {

    private final Dungeon plugin;
    private final File arenasFolder;
    private final Map<String, DungeonArena> arenas = new ConcurrentHashMap<>();

    public ArenaManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        this.arenasFolder = new File(plugin.getDataFolder(), "arenas");
        loadAll();
    }

    public void loadAll() {
        arenas.clear();
        if (!arenasFolder.exists()) {
            arenasFolder.mkdirs();
            // Default template will be saved if folder is empty
        }

        File[] files = arenasFolder.listFiles((dir, name) -> name.endsWith(".yml") || name.endsWith(".yaml"));
        if (files != null) {
            for (File file : files) {
                String id = file.getName().substring(0, file.getName().lastIndexOf('.')).toLowerCase();
                try {
                    YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                    DungeonArena arena = DungeonArena.fromConfiguration(id, config);
                    arenas.put(id, arena);
                } catch (Exception e) {
                    plugin.getComponentLogger().error(Component.text("Failed to load arena file: " + file.getName()), e);
                }
            }
        }
        plugin.getComponentLogger().info(Component.text("Loaded " + arenas.size() + " dungeon arenas."));
    }

    public void reload() {
        loadAll();
    }

    @NotNull
    public Optional<DungeonArena> getArena(@NotNull String id) {
        return Optional.ofNullable(arenas.get(id.toLowerCase()));
    }

    @NotNull
    public Collection<DungeonArena> getAllArenas() {
        return arenas.values();
    }

    public void registerArena(@NotNull DungeonArena arena) {
        arenas.put(arena.getId().toLowerCase(), arena);
        saveArena(arena);
    }

    public boolean removeArena(@NotNull String id) {
        DungeonArena removed = arenas.remove(id.toLowerCase());
        if (removed != null) {
            File file = new File(arenasFolder, id.toLowerCase() + ".yml");
            if (file.exists()) {
                file.delete();
            }
            return true;
        }
        return false;
    }

    public void saveArena(@NotNull DungeonArena arena) {
        if (!arenasFolder.exists()) {
            arenasFolder.mkdirs();
        }
        File file = new File(arenasFolder, arena.getId().toLowerCase() + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        arena.saveToConfiguration(config);
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getComponentLogger().error(Component.text("Failed to save arena to " + file.getName()), e);
        }
    }
}
