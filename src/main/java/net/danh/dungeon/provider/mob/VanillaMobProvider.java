package net.danh.dungeon.provider.mob;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.api.mob.MobProvider;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VanillaMobProvider implements MobProvider {

    private final Dungeon plugin;

    public VanillaMobProvider(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getId() {
        return "VANILLA";
    }

    @Override
    @NotNull
    public CompletableFuture<Optional<Entity>> spawnMob(@NotNull Location location, @NotNull DungeonMobSpec spec) {
        CompletableFuture<Optional<Entity>> future = new CompletableFuture<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                EntityType type = spec.entityType();
                if (type == null || location.getWorld() == null) {
                    future.complete(Optional.empty());
                    return;
                }

                Entity entity = location.getWorld().spawnEntity(location, type);
                if (entity instanceof LivingEntity living) {
                    living.setRemoveWhenFarAway(false);

                    if (spec.customName() != null && !spec.customName().isBlank()) {
                        living.customName(TextUtil.parse(spec.customName()));
                        living.setCustomNameVisible(true);
                    }

                    if (spec.maxHealth() > 0) {
                        AttributeInstance healthAttr = living.getAttribute(Attribute.MAX_HEALTH);
                        if (healthAttr != null) {
                            healthAttr.setBaseValue(spec.maxHealth());
                            living.setHealth(spec.maxHealth());
                        }
                    }

                    if (spec.attackDamage() > 0) {
                        AttributeInstance dmgAttr = living.getAttribute(Attribute.ATTACK_DAMAGE);
                        if (dmgAttr != null) {
                            dmgAttr.setBaseValue(spec.attackDamage());
                        }
                    }

                    if (spec.movementSpeed() > 0) {
                        AttributeInstance speedAttr = living.getAttribute(Attribute.MOVEMENT_SPEED);
                        if (speedAttr != null) {
                            speedAttr.setBaseValue(spec.movementSpeed());
                        }
                    }

                    EntityEquipment eq = living.getEquipment();
                    if (eq != null) {
                        if (spec.helmet() != null) eq.setHelmet(spec.helmet());
                        if (spec.chestplate() != null) eq.setChestplate(spec.chestplate());
                        if (spec.leggings() != null) eq.setLeggings(spec.leggings());
                        if (spec.boots() != null) eq.setBoots(spec.boots());
                        if (spec.mainHand() != null) eq.setItemInMainHand(spec.mainHand());
                        if (spec.offHand() != null) eq.setItemInOffHand(spec.offHand());

                        eq.setHelmetDropChance(0.0f);
                        eq.setChestplateDropChance(0.0f);
                        eq.setLeggingsDropChance(0.0f);
                        eq.setBootsDropChance(0.0f);
                        eq.setItemInMainHandDropChance(0.0f);
                        eq.setItemInOffHandDropChance(0.0f);
                    }
                }

                future.complete(Optional.of(entity));
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });

        return future;
    }

    @Override
    public boolean isProviderMob(@NotNull Entity entity) {
        return true;
    }

    @Override
    @Nullable
    public String getMobIdentifier(@NotNull Entity entity) {
        return entity.getType().name();
    }
}
