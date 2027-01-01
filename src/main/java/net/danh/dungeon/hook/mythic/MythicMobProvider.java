package net.danh.dungeon.hook.mythic;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.api.mob.MobProvider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MythicMobProvider implements MobProvider {

    private final Dungeon plugin;

    public MythicMobProvider(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "MYTHICMOBS";
    }

    @Override
    @NotNull
    public CompletableFuture<Optional<Entity>> spawnMob(@NotNull Location location, @NotNull DungeonMobSpec spec) {
        return spawnMob(location, spec, 1.0);
    }

    @Override
    @NotNull
    public CompletableFuture<Optional<Entity>> spawnMob(@NotNull Location location, @NotNull DungeonMobSpec spec, double level) {
        CompletableFuture<Optional<Entity>> future = new CompletableFuture<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                String mobId = spec.externalMobId();
                if (mobId == null || mobId.isBlank()) {
                    future.complete(Optional.empty());
                    return;
                }
                Optional<MythicMob> mob = MythicBukkit.inst().getMobManager().getMythicMob(mobId);
                if (mob.isPresent()) {
                    ActiveMob activeMob = mob.get().spawn(BukkitAdapter.adapt(location), Math.max(1.0, level));
                    if (activeMob != null && activeMob.getEntity() != null) {
                        Entity entity = BukkitAdapter.adapt(activeMob.getEntity());
                        future.complete(Optional.ofNullable(entity));
                    } else {
                        future.complete(Optional.empty());
                    }
                } else {
                    future.complete(Optional.empty());
                }
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

    @Override
    public boolean isProviderMob(@NotNull Entity entity) {
        try {
            return MythicBukkit.inst().getMobManager().getActiveMob(entity.getUniqueId()).isPresent();
        } catch (Exception ignored) {
            return false;
        }
    }

    @Override
    @Nullable
    public String getMobIdentifier(@NotNull Entity entity) {
        try {
            ActiveMob activeMob = MythicBukkit.inst().getMobManager().getActiveMob(entity.getUniqueId()).orElse(null);
            if (activeMob != null && activeMob.getType() != null) {
                return activeMob.getType().getInternalName();
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
