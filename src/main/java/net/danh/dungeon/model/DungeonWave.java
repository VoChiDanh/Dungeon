package net.danh.dungeon.model;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonWave {

    private final int waveNumber;
    private String displayName;
    private int delaySeconds;
    private String conditionType;
    private int surviveTimeSeconds;
    private final List<MobSpawnerPoint> spawners;
    private final List<DungeonMobSpec> mobs;
    private Location objectiveLocation;
    private RelativeVector objectiveRelative;
    private double objectiveRadius = 4.0;

    public DungeonWave(int waveNumber, @NotNull String displayName, int delaySeconds,
                       @NotNull String conditionType, int surviveTimeSeconds,
                       @NotNull List<MobSpawnerPoint> spawners, @NotNull List<DungeonMobSpec> mobs) {
        this.waveNumber = waveNumber;
        this.displayName = displayName;
        this.delaySeconds = delaySeconds;
        this.conditionType = conditionType;
        this.surviveTimeSeconds = surviveTimeSeconds;
        this.spawners = new ArrayList<>(spawners);
        this.mobs = new ArrayList<>(mobs);
    }

    public int getWaveNumber() {
        return waveNumber;
    }

    @NotNull
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(@NotNull String displayName) {
        this.displayName = displayName;
    }

    public int getDelaySeconds() {
        return delaySeconds;
    }

    public void setDelaySeconds(int delaySeconds) {
        this.delaySeconds = delaySeconds;
    }

    @NotNull
    public String getConditionType() {
        return conditionType;
    }

    public void setConditionType(@NotNull String conditionType) {
        this.conditionType = conditionType;
    }

    public int getSurviveTimeSeconds() {
        return surviveTimeSeconds;
    }

    public void setSurviveTimeSeconds(int surviveTimeSeconds) {
        this.surviveTimeSeconds = surviveTimeSeconds;
    }

    @NotNull
    public List<MobSpawnerPoint> getSpawners() {
        return spawners;
    }

    @NotNull
    public List<DungeonMobSpec> getMobs() {
        return mobs;
    }

    @Nullable
    public Location getObjectiveLocation() {
        return objectiveLocation;
    }

    public void setObjectiveLocation(@Nullable Location objectiveLocation) {
        this.objectiveLocation = objectiveLocation;
    }

    @Nullable
    public RelativeVector getObjectiveRelative() {
        return objectiveRelative;
    }

    public void setObjectiveRelative(@Nullable RelativeVector objectiveRelative) {
        this.objectiveRelative = objectiveRelative;
    }

    public double getObjectiveRadius() {
        return objectiveRadius;
    }

    public void setObjectiveRadius(double objectiveRadius) {
        this.objectiveRadius = Math.max(1.0, objectiveRadius);
    }

    @Nullable
    public static DungeonWave fromSection(int waveNumber, @Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        String displayName = section.getString("display-name", "Wave " + waveNumber);
        int delay = section.getInt("delay-seconds", 5);

        String condType = "KILL_ALL";
        int surviveTime = 60;
        Location objLoc = null;
        RelativeVector objRel = null;
        double objRadius = 4.0;
        ConfigurationSection condSec = section.getConfigurationSection("condition");
        if (condSec != null) {
            condType = condSec.getString("type", "KILL_ALL");
            surviveTime = condSec.getInt("survive-time-seconds", 60);
            objLoc = LocationUtil.fromSection(condSec.getConfigurationSection("objective-location"));
            objRel = RelativeVector.fromSection(condSec.getConfigurationSection("objective-relative-location"));
            objRadius = condSec.getDouble("objective-radius", 4.0);
        }

        List<MobSpawnerPoint> spawnersList = new ArrayList<>();
        ConfigurationSection spSec = section.getConfigurationSection("spawners");
        if (spSec != null) {
            for (String key : spSec.getKeys(false)) {
                MobSpawnerPoint pt = MobSpawnerPoint.fromSection(spSec.getConfigurationSection(key));
                if (pt != null) {
                    spawnersList.add(pt);
                }
            }
        }
        ConfigurationSection relSpSec = section.getConfigurationSection("relative-spawners");
        if (relSpSec != null) {
            for (String key : relSpSec.getKeys(false)) {
                MobSpawnerPoint pt = MobSpawnerPoint.fromSection(relSpSec.getConfigurationSection(key));
                if (pt != null) {
                    spawnersList.add(pt);
                }
            }
        }

        List<DungeonMobSpec> mobsList = new ArrayList<>();
        ConfigurationSection mobsSec = section.getConfigurationSection("mobs");
        if (mobsSec != null) {
            for (String key : mobsSec.getKeys(false)) {
                ConfigurationSection mSec = mobsSec.getConfigurationSection(key);
                if (mSec == null) continue;

                String provider = mSec.getString("provider", "VANILLA");
                String typeStr = mSec.getString("type", "ZOMBIE");
                EntityType entityType = null;
                try {
                    entityType = EntityType.valueOf(typeStr.toUpperCase());
                } catch (Exception ignored) {
                }

                String name = mSec.getString("name");
                String extId = mSec.getString("mob-id");
                double hp = mSec.getDouble("health", 20.0);
                double dmg = mSec.getDouble("damage", 3.0);
                double speed = mSec.getDouble("speed", 0.23);
                int amount = mSec.getInt("amount", 1);

                ItemStack helm = null;
                ItemStack chest = null;
                ItemStack legs = null;
                ItemStack boots = null;
                ItemStack mainH = null;
                ItemStack offH = null;

                ConfigurationSection eqSec = mSec.getConfigurationSection("equipment");
                if (eqSec != null) {
                    helm = readItem(eqSec, "helmet");
                    chest = readItem(eqSec, "chestplate");
                    legs = readItem(eqSec, "leggings");
                    boots = readItem(eqSec, "boots");
                    mainH = readItem(eqSec, "weapon");
                    if (mainH == null) mainH = readItem(eqSec, "main-hand");
                    offH = readItem(eqSec, "off-hand");
                }

                mobsList.add(new DungeonMobSpec(provider, entityType, name, extId, hp, dmg, speed, amount,
                        helm, chest, legs, boots, mainH, offH));
            }
        }

        DungeonWave wave = new DungeonWave(waveNumber, displayName, delay, condType, surviveTime, spawnersList, mobsList);
        wave.setObjectiveLocation(objLoc);
        wave.setObjectiveRelative(objRel);
        wave.setObjectiveRadius(objRadius);
        return wave;
    }

    public void toSection(@NotNull ConfigurationSection section) {
        section.set("display-name", displayName);
        section.set("delay-seconds", delaySeconds);

        ConfigurationSection condSec = section.createSection("condition");
        condSec.set("type", conditionType);
        if (conditionType.equalsIgnoreCase("SURVIVE_TIME")) {
            condSec.set("survive-time-seconds", surviveTimeSeconds);
        } else if (conditionType.equalsIgnoreCase("REACH_LOCATION")) {
            condSec.set("objective-radius", objectiveRadius);
            if (objectiveLocation != null) {
                LocationUtil.toSection(condSec.createSection("objective-location"), objectiveLocation);
            }
            if (objectiveRelative != null) {
                objectiveRelative.toSection(condSec.createSection("objective-relative-location"));
            }
        }

        if (!spawners.isEmpty()) {
            ConfigurationSection spSec = section.createSection("spawners");
            int i = 0;
            for (MobSpawnerPoint sp : spawners) {
                ConfigurationSection child = spSec.createSection(String.valueOf(++i));
                sp.toSection(child);
            }
        }

        if (!mobs.isEmpty()) {
            ConfigurationSection mobsSec = section.createSection("mobs");
            int i = 0;
            for (DungeonMobSpec mob : mobs) {
                ConfigurationSection child = mobsSec.createSection(String.valueOf(++i));
                child.set("provider", mob.providerId());
                if (mob.entityType() != null) {
                    child.set("type", mob.entityType().name());
                }
                if (mob.customName() != null) {
                    child.set("name", mob.customName());
                }
                if (mob.externalMobId() != null) {
                    child.set("mob-id", mob.externalMobId());
                }
                child.set("health", mob.maxHealth());
                child.set("damage", mob.attackDamage());
                child.set("speed", mob.movementSpeed());
                child.set("amount", mob.amount());

                if (mob.helmet() != null || mob.chestplate() != null || mob.leggings() != null
                        || mob.boots() != null || mob.mainHand() != null || mob.offHand() != null) {
                    ConfigurationSection eq = child.createSection("equipment");
                    writeItem(eq, "helmet", mob.helmet());
                    writeItem(eq, "chestplate", mob.chestplate());
                    writeItem(eq, "leggings", mob.leggings());
                    writeItem(eq, "boots", mob.boots());
                    writeItem(eq, "main-hand", mob.mainHand());
                    writeItem(eq, "off-hand", mob.offHand());
                }
            }
        }
    }

    @Nullable
    private static ItemStack readItem(@NotNull ConfigurationSection section, @NotNull String key) {
        if (!section.contains(key)) return null;
        if (section.isItemStack(key)) {
            return section.getItemStack(key);
        }
        ConfigurationSection itemSec = section.getConfigurationSection(key);
        if (itemSec != null) {
            String typeStr = itemSec.getString("type");
            if (typeStr != null) {
                Material mat = Material.matchMaterial(typeStr);
                if (mat != null) {
                    return new ItemStack(mat);
                }
            }
        }
        return null;
    }

    private static void writeItem(@NotNull ConfigurationSection section, @NotNull String key, @Nullable ItemStack item) {
        if (item == null || item.getType().isAir()) return;
        section.set(key, item);
    }
}
