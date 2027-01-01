package net.danh.dungeon.api.affix;

import net.danh.dungeon.model.DungeonSession;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface AffixProvider {

    @NotNull
    String getId();

    void onMobDamagePlayer(@NotNull DungeonSession session, @NotNull LivingEntity mob, @NotNull Player victim, double damage);
}
