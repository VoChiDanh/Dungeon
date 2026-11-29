package net.danh.dungeon.provider.condition;

import java.util.UUID;
import net.danh.dungeon.api.condition.WaveConditionProvider;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonPlayer;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.model.DungeonWave;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReachLocationCondition implements WaveConditionProvider {

    @Override
    @NotNull
    public String getId() {
        return "REACH_LOCATION";
    }

    @Override
    public boolean isWaveComplete(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        Location target = resolveTarget(session, wave);
        if (target == null || target.getWorld() == null) {
            return true;
        }

        double radius = wave.getObjectiveRadius();
        double radiusSquared = radius * radius;

        spawnBeaconParticles(target, radius);

        for (UUID playerId : session.getPlayerUuids()) {
            DungeonPlayer dp = session.getPlayers().get(playerId);
            if (dp != null && dp.isEliminated()) {
                continue;
            }
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.getWorld().equals(target.getWorld())) {
                if (player.getLocation().distanceSquared(target) <= radiusSquared) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private Location resolveTarget(@NotNull DungeonSession session, @NotNull DungeonWave wave) {
        if (session.getArena().getInstanceMode() == DungeonInstanceMode.SCHEMATIC_BASED
                && wave.getObjectiveRelative() != null
                && session.getOriginLocation() != null) {
            return wave.getObjectiveRelative().toLocation(session.getOriginLocation());
        }

        Location loc = wave.getObjectiveLocation();
        if (loc != null && session.getSessionWorld() != null) {
            Location cloned = loc.clone();
            cloned.setWorld(session.getSessionWorld());
            return cloned;
        }
        return loc;
    }

    private void spawnBeaconParticles(@NotNull Location center, double radius) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        int points = 12;
        for (int i = 0; i < points; i++) {
            double angle = 2.0 * Math.PI * i / points;
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            world.spawnParticle(Particle.END_ROD, x, center.getY() + 0.5, z, 1, 0.0, 0.1, 0.0, 0.0);
        }
    }
}
