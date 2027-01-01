package net.danh.dungeon.manager;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.instance.structure.StarterTemplateGenerator;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class EditorManager {

    private final Dungeon plugin;
    private final Map<UUID, Consumer<String>> pendingChatInputs = new ConcurrentHashMap<>();
    private final Map<UUID, DungeonArena> editingArenas = new ConcurrentHashMap<>();

    public EditorManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void setEditingArena(@NotNull UUID adminUuid, @NotNull DungeonArena arena) {
        editingArenas.put(adminUuid, arena);
    }

    @Nullable
    public DungeonArena getEditingArena(@NotNull UUID adminUuid) {
        return editingArenas.get(adminUuid);
    }

    public void removeEditingArena(@NotNull UUID adminUuid) {
        editingArenas.remove(adminUuid);
    }

    public void requestChatInput(@NotNull Player player, @NotNull String promptKey, @NotNull Consumer<String> onInput) {
        player.closeInventory();
        plugin.getLanguageManager().sendMessage(player, promptKey);
        plugin.getLanguageManager().sendMessage(player, "general.cancel-hint");
        pendingChatInputs.put(player.getUniqueId(), onInput);
    }

    public boolean hasPendingInput(@NotNull UUID playerUuid) {
        return pendingChatInputs.containsKey(playerUuid);
    }

    public void clearPendingInput(@NotNull UUID playerUuid) {
        pendingChatInputs.remove(playerUuid);
    }

    public boolean handleChatInput(@NotNull Player player, @NotNull String message) {
        Consumer<String> callback = pendingChatInputs.remove(player.getUniqueId());
        if (callback == null) {
            return false;
        }

        if (message.equalsIgnoreCase("cancel")) {
            plugin.getLanguageManager().sendMessage(player, "general.cancelled");
            return true;
        }

        callback.accept(message);
        return true;
    }

    public void setupStudioForAdmin(@NotNull Player admin, @NotNull DungeonArena arena) {
        arena.setInstanceMode(DungeonInstanceMode.SCHEMATIC_BASED);
        String sharedWorldName = plugin.getConfigManager().getSharedWorldName();
        World sharedWorld = plugin.getWorldInstanceManager().getOrCreateSharedVoidWorld(sharedWorldName);

        // Teleport admin to a high studio coordinate
        Location studioCenter = new Location(sharedWorld, 500000.0, 64.0, 500000.0);
        StarterTemplateGenerator.generateStarterRoom(studioCenter);
        admin.teleport(studioCenter.clone().add(0, 1, 0));

        plugin.getLanguageManager().sendMessage(admin, "editor.studio-tp");
        plugin.getLanguageManager().sendMessage(admin, "editor.studio-hint");
    }

    public void saveStudioSchematic(@NotNull Player admin, @NotNull DungeonArena arena) {
        String sharedWorldName = plugin.getConfigManager().getSharedWorldName();
        World sharedWorld = plugin.getWorldInstanceManager().getOrCreateSharedVoidWorld(sharedWorldName);
        Location studioCenter = new Location(sharedWorld, 500000.0, 64.0, 500000.0);

        Location min = studioCenter.clone().add(-15, -2, -15);
        Location max = studioCenter.clone().add(15, 10, 15);

        File schemFolder = new File(plugin.getDataFolder(), "schematics");
        File targetFile = new File(schemFolder, arena.getSchematicFile());

        plugin.getStructureAdapter().saveStructure(targetFile, min, max, studioCenter).thenRun(() -> {
            plugin.getLanguageManager().sendMessage(admin, "editor.schematic-saved", Map.of("file", arena.getSchematicFile()));
            plugin.getArenaManager().saveArena(arena);
        }).exceptionally(ex -> {
            plugin.getLanguageManager().sendMessage(admin, "editor.schematic-save-failed");
            return null;
        });
    }
}
