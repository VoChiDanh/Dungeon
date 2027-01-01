package net.danh.dungeon.api.action;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonPlayer;
import net.danh.dungeon.model.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StageActionContext {

    private final Dungeon plugin;
    private final DungeonSession session;

    public StageActionContext(@NotNull Dungeon plugin, @NotNull DungeonSession session) {
        this.plugin = plugin;
        this.session = session;
    }

    @NotNull
    public Dungeon getPlugin() {
        return plugin;
    }

    @NotNull
    public DungeonSession getSession() {
        return session;
    }

    @NotNull
    public List<Player> getOnlineAlivePlayers() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : session.getPlayerUuids()) {
            DungeonPlayer dp = session.getPlayers().get(uuid);
            if (dp != null && dp.isEliminated()) {
                continue;
            }
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                list.add(p);
            }
        }
        return list;
    }

    @NotNull
    public List<Player> getAllOnlinePlayers() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : session.getPlayerUuids()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                list.add(p);
            }
        }
        return list;
    }

    @Nullable
    public Location resolveLocation(@Nullable String raw) {
        if (raw == null || raw.isBlank() || "NONE".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        String[] parts = raw.split(",");
        if (parts.length < 3) {
            return null;
        }
        try {
            double x = Double.parseDouble(parts[0].trim());
            double y = Double.parseDouble(parts[1].trim());
            double z = Double.parseDouble(parts[2].trim());
            float yaw = parts.length >= 4 ? Float.parseFloat(parts[3].trim()) : 0.0f;
            float pitch = parts.length >= 5 ? Float.parseFloat(parts[4].trim()) : 0.0f;

            if (session.getArena().getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED
                    && session.getOriginLocation() != null) {
                Location origin = session.getOriginLocation();
                return new Location(origin.getWorld(), origin.getX() + x, origin.getY() + y, origin.getZ() + z, yaw, pitch);
            }
            World world = session.getSessionWorld();
            if (world == null) {
                world = Bukkit.getWorlds().get(0);
            }
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public void jumpToStage(int targetStageNumber) {
        session.setPendingJumpStage(targetStageNumber);
    }

    public void setCheckpoint(@NotNull Location location) {
        session.setCheckpointLocation(location);
    }
}
