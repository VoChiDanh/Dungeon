package net.danh.dungeon.snapshot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlayerSnapshot {

    private final UUID playerUuid;
    private final ItemStack[] contents;
    private final ItemStack[] armor;
    private final ItemStack offHand;
    private final double health;
    private final int foodLevel;
    private final int level;
    private final float exp;
    private final GameMode gameMode;
    private final Collection<PotionEffect> potionEffects;

    public PlayerSnapshot(@NotNull Player player) {
        this.playerUuid = player.getUniqueId();
        this.contents = player.getInventory().getContents();
        this.armor = player.getInventory().getArmorContents();
        this.offHand = player.getInventory().getItemInOffHand().clone();
        this.health = player.getHealth();
        this.foodLevel = player.getFoodLevel();
        this.level = player.getLevel();
        this.exp = player.getExp();
        this.gameMode = player.getGameMode();
        this.potionEffects = new ArrayList<>(player.getActivePotionEffects());
    }

    public PlayerSnapshot(@NotNull UUID playerUuid,
                          @NotNull ItemStack[] contents,
                          @NotNull ItemStack[] armor,
                          @Nullable ItemStack offHand,
                          double health,
                          int foodLevel,
                          int level,
                          float exp,
                          @NotNull GameMode gameMode,
                          @NotNull Collection<PotionEffect> potionEffects) {
        this.playerUuid = playerUuid;
        this.contents = contents;
        this.armor = armor;
        this.offHand = offHand;
        this.health = health;
        this.foodLevel = foodLevel;
        this.level = level;
        this.exp = exp;
        this.gameMode = gameMode;
        this.potionEffects = potionEffects;
    }

    public void restoreToPlayer(@NotNull Player player) {
        player.getInventory().setContents(contents);
        player.getInventory().setArmorContents(armor);
        if (offHand != null) {
            player.getInventory().setItemInOffHand(offHand);
        }
        player.setHealth(Math.min(player.getMaxHealth(), Math.max(1.0, health)));
        player.setFoodLevel(foodLevel);
        player.setLevel(level);
        player.setExp(exp);
        player.setGameMode(gameMode);

        for (PotionEffect current : player.getActivePotionEffects()) {
            player.removePotionEffect(current.getType());
        }
        for (PotionEffect effect : potionEffects) {
            player.addPotionEffect(effect);
        }
    }

    public void saveToSection(@NotNull ConfigurationSection section) {
        section.set("uuid", playerUuid.toString());
        section.set("contents", contents);
        section.set("armor", armor);
        section.set("offhand", offHand);
        section.set("health", health);
        section.set("food", foodLevel);
        section.set("level", level);
        section.set("exp", (double) exp);
        section.set("gamemode", gameMode.name());

        List<String> effectStrings = new ArrayList<>();
        for (PotionEffect effect : potionEffects) {
            effectStrings.add(effect.getType().getName() + ";" + effect.getDuration() + ";" + effect.getAmplifier());
        }
        section.set("effects", effectStrings);
    }

    @Nullable
    public static PlayerSnapshot loadFromSection(@NotNull ConfigurationSection section) {
        String uuidStr = section.getString("uuid");
        if (uuidStr == null) return null;
        UUID uuid = UUID.fromString(uuidStr);

        List<?> rawContents = section.getList("contents");
        ItemStack[] contents = rawContents != null ? rawContents.toArray(new ItemStack[0]) : new ItemStack[0];

        List<?> rawArmor = section.getList("armor");
        ItemStack[] armor = rawArmor != null ? rawArmor.toArray(new ItemStack[0]) : new ItemStack[0];

        ItemStack offHand = section.getItemStack("offhand");
        double health = section.getDouble("health", 20.0);
        int food = section.getInt("food", 20);
        int level = section.getInt("level", 0);
        float exp = (float) section.getDouble("exp", 0.0);

        String gmName = section.getString("gamemode", "SURVIVAL");
        GameMode gm;
        try {
            gm = GameMode.valueOf(gmName.toUpperCase());
        } catch (IllegalArgumentException e) {
            gm = GameMode.SURVIVAL;
        }

        List<PotionEffect> effects = new ArrayList<>();
        List<String> rawEffects = section.getStringList("effects");
        for (String raw : rawEffects) {
            String[] parts = raw.split(";");
            if (parts.length >= 3) {
                PotionEffectType type = PotionEffectType.getByName(parts[0]);
                if (type != null) {
                    try {
                        int dur = Integer.parseInt(parts[1]);
                        int amp = Integer.parseInt(parts[2]);
                        effects.add(new PotionEffect(type, dur, amp));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return new PlayerSnapshot(uuid, contents, armor, offHand, health, food, level, exp, gm, effects);
    }

    @NotNull
    public UUID getPlayerUuid() {
        return playerUuid;
    }
}
