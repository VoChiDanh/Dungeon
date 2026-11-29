package net.danh.dungeon.model;

import java.util.ArrayList;
import java.util.List;
import net.danh.dungeon.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonArena {

    private final String id;
    private String displayName;
    private List<String> description;
    private Material icon;
    private DungeonInstanceMode instanceMode;
    private String schematicFile;

    private int minPlayers;
    private int maxPlayers;
    private int timeLimitSeconds;
    private int livesPerPlayer;
    private int cooldownSeconds;

    private Location lobbyLocation;
    private Location startLocation;
    private Location exitLocation;

    private RelativeVector relativeLobby;
    private RelativeVector relativeStart;

    private DungeonRules rules;
    private final List<DungeonGate> gates;
    private final List<DungeonWave> waves;

    private ConfigurationSection requirementsSection;
    private ConfigurationSection rewardsSection;
    private ConfigurationSection lootChestSection;

    private boolean enabled;

    public DungeonArena(@NotNull String id) {
        this.id = id;
        this.displayName = "<gradient:#ffaa00:#ff5555>" + id + "</gradient>";
        this.description = new ArrayList<>(List.of("<gray>A challenging dungeon adventure.</gray>"));
        this.icon = Material.IRON_SWORD;
        this.instanceMode = DungeonInstanceMode.WORLD_BASED;
        this.schematicFile = id + ".nbt";

        this.minPlayers = 1;
        this.maxPlayers = 4;
        this.timeLimitSeconds = 300;
        this.livesPerPlayer = 3;
        this.cooldownSeconds = 0;

        this.rules = DungeonRules.defaults();
        this.gates = new ArrayList<>();
        this.waves = new ArrayList<>();
        this.requirementsSection = new YamlConfiguration().createSection("requirements");
        this.rewardsSection = new YamlConfiguration().createSection("rewards");
        this.enabled = false;
    }

    @NotNull
    public String getId() {
        return id;
    }

    @NotNull
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(@NotNull String displayName) {
        this.displayName = displayName;
    }

    @NotNull
    public List<String> getDescription() {
        return description;
    }

    public void setDescription(@NotNull List<String> description) {
        this.description = description;
    }

    @NotNull
    public Material getIcon() {
        return icon;
    }

    public void setIcon(@NotNull Material icon) {
        this.icon = icon;
    }

    @NotNull
    public DungeonInstanceMode getInstanceMode() {
        return instanceMode;
    }

    public void setInstanceMode(@NotNull DungeonInstanceMode instanceMode) {
        this.instanceMode = instanceMode;
    }

    @NotNull
    public String getSchematicFile() {
        return schematicFile != null ? schematicFile : id + ".nbt";
    }

    public void setSchematicFile(@NotNull String schematicFile) {
        this.schematicFile = schematicFile;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public void setMinPlayers(int minPlayers) {
        this.minPlayers = Math.max(1, minPlayers);
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = Math.max(1, maxPlayers);
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public void setTimeLimitSeconds(int timeLimitSeconds) {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public int getLivesPerPlayer() {
        return livesPerPlayer;
    }

    public void setLivesPerPlayer(int livesPerPlayer) {
        this.livesPerPlayer = Math.max(1, livesPerPlayer);
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public void setCooldownSeconds(int cooldownSeconds) {
        this.cooldownSeconds = Math.max(0, cooldownSeconds);
    }

    @Nullable
    public Location getLobbyLocation() {
        return lobbyLocation;
    }

    public void setLobbyLocation(@Nullable Location lobbyLocation) {
        this.lobbyLocation = lobbyLocation;
    }

    @Nullable
    public Location getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(@Nullable Location startLocation) {
        this.startLocation = startLocation;
    }

    @Nullable
    public Location getExitLocation() {
        return exitLocation;
    }

    public void setExitLocation(@Nullable Location exitLocation) {
        this.exitLocation = exitLocation;
    }

    @Nullable
    public RelativeVector getRelativeLobby() {
        return relativeLobby;
    }

    public void setRelativeLobby(@Nullable RelativeVector relativeLobby) {
        this.relativeLobby = relativeLobby;
    }

    @Nullable
    public RelativeVector getRelativeStart() {
        return relativeStart;
    }

    public void setRelativeStart(@Nullable RelativeVector relativeStart) {
        this.relativeStart = relativeStart;
    }

    @NotNull
    public DungeonRules getRules() {
        return rules;
    }

    public void setRules(@NotNull DungeonRules rules) {
        this.rules = rules;
    }

    @NotNull
    public List<DungeonGate> getGates() {
        return gates;
    }

    @NotNull
    public List<DungeonWave> getWaves() {
        return waves;
    }

    @Nullable
    public ConfigurationSection getRequirementsSection() {
        return requirementsSection;
    }

    public void setRequirementsSection(@Nullable ConfigurationSection requirementsSection) {
        this.requirementsSection = requirementsSection;
    }

    @Nullable
    public ConfigurationSection getRewardsSection() {
        return rewardsSection;
    }

    public void setRewardsSection(@Nullable ConfigurationSection rewardsSection) {
        this.rewardsSection = rewardsSection;
    }

    @Nullable
    public ConfigurationSection getLootChestSection() {
        return lootChestSection;
    }

    public void setLootChestSection(@Nullable ConfigurationSection lootChestSection) {
        this.lootChestSection = lootChestSection;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public static DungeonArena fromConfiguration(@NotNull String id, @NotNull ConfigurationSection config) {
        DungeonArena arena = new DungeonArena(id);
        arena.displayName = config.getString("display-name", arena.displayName);
        arena.description = config.getStringList("description");
        if (arena.description.isEmpty()) {
            arena.description = List.of("<gray>A challenging dungeon adventure.</gray>");
        }

        String iconStr = config.getString("icon", "IRON_SWORD");
        Material mat = Material.matchMaterial(iconStr);
        arena.icon = mat != null ? mat : Material.IRON_SWORD;

        String modeStr = config.getString("instance-mode", "WORLD_BASED");
        try {
            arena.instanceMode = DungeonInstanceMode.valueOf(modeStr.toUpperCase());
        } catch (Exception ignored) {
            arena.instanceMode = DungeonInstanceMode.WORLD_BASED;
        }

        arena.schematicFile = config.getString("schematic-file", id + ".nbt");
        arena.enabled = config.getBoolean("enabled", false);

        ConfigurationSection settings = config.getConfigurationSection("settings");
        if (settings != null) {
            arena.minPlayers = settings.getInt("min-players", 1);
            arena.maxPlayers = settings.getInt("max-players", 4);
            arena.timeLimitSeconds = settings.getInt("time-limit-seconds", 300);
            arena.livesPerPlayer = settings.getInt("lives-per-player", 3);
            arena.cooldownSeconds = settings.getInt("cooldown-seconds", 0);
        }

        ConfigurationSection locs = config.getConfigurationSection("locations");
        if (locs != null) {
            arena.lobbyLocation = LocationUtil.fromSection(locs.getConfigurationSection("lobby"));
            arena.startLocation = LocationUtil.fromSection(locs.getConfigurationSection("start"));
            arena.exitLocation = LocationUtil.fromSection(locs.getConfigurationSection("exit"));
        }

        ConfigurationSection relLocs = config.getConfigurationSection("relative-locations");
        if (relLocs != null) {
            arena.relativeLobby = RelativeVector.fromSection(relLocs.getConfigurationSection("lobby"));
            arena.relativeStart = RelativeVector.fromSection(relLocs.getConfigurationSection("start"));
            if (arena.exitLocation == null) {
                arena.exitLocation = LocationUtil.fromSection(relLocs.getConfigurationSection("exit"));
            }
        }

        ConfigurationSection rulesSec = config.getConfigurationSection("rules");
        if (rulesSec != null) {
            arena.rules = new DungeonRules(
                    rulesSec.getBoolean("allow-block-break", false),
                    rulesSec.getBoolean("allow-block-place", false),
                    rulesSec.getBoolean("allow-pvp", false),
                    rulesSec.getBoolean("keep-inventory-on-death", true),
                    rulesSec.getBoolean("allow-hunger", true),
                    rulesSec.getBoolean("save-and-restore-inventory", false),
                    rulesSec.getBoolean("block-ender-pearls", true),
                    rulesSec.getBoolean("prevent-item-dropping", true),
                    rulesSec.getBoolean("clear-mob-drops", true)
            );
        }

        ConfigurationSection gatesSec = config.getConfigurationSection("gates");
        if (gatesSec != null) {
            for (String gateKey : gatesSec.getKeys(false)) {
                DungeonGate gate = DungeonGate.fromSection(gateKey, gatesSec.getConfigurationSection(gateKey));
                if (gate != null) {
                    arena.gates.add(gate);
                }
            }
        }

        ConfigurationSection wavesSec = config.getConfigurationSection("waves");
        if (wavesSec != null) {
            for (String waveKey : wavesSec.getKeys(false)) {
                int waveNum = 1;
                try {
                    waveNum = Integer.parseInt(waveKey);
                } catch (Exception ignored) {
                }
                DungeonWave wave = DungeonWave.fromSection(waveNum, wavesSec.getConfigurationSection(waveKey));
                if (wave != null) {
                    arena.waves.add(wave);
                }
            }
            arena.waves.sort((w1, w2) -> Integer.compare(w1.getWaveNumber(), w2.getWaveNumber()));
        }

        arena.requirementsSection = config.getConfigurationSection("requirements");
        arena.rewardsSection = config.getConfigurationSection("rewards");
        arena.lootChestSection = config.getConfigurationSection("loot-chest");

        return arena;
    }

    public void saveToConfiguration(@NotNull ConfigurationSection config) {
        config.set("id", id);
        config.set("display-name", displayName);
        config.set("description", description);
        config.set("icon", icon.name());
        config.set("instance-mode", instanceMode.name());
        config.set("schematic-file", schematicFile);
        config.set("enabled", enabled);

        ConfigurationSection settings = config.createSection("settings");
        settings.set("min-players", minPlayers);
        settings.set("max-players", maxPlayers);
        settings.set("time-limit-seconds", timeLimitSeconds);
        settings.set("lives-per-player", livesPerPlayer);
        settings.set("cooldown-seconds", cooldownSeconds);

        ConfigurationSection locs = config.createSection("locations");
        if (lobbyLocation != null) LocationUtil.toSection(locs.createSection("lobby"), lobbyLocation);
        if (startLocation != null) LocationUtil.toSection(locs.createSection("start"), startLocation);
        if (exitLocation != null) LocationUtil.toSection(locs.createSection("exit"), exitLocation);

        if (relativeLobby != null || relativeStart != null) {
            ConfigurationSection relLocs = config.createSection("relative-locations");
            if (relativeLobby != null) relativeLobby.toSection(relLocs.createSection("lobby"));
            if (relativeStart != null) relativeStart.toSection(relLocs.createSection("start"));
            if (exitLocation != null) LocationUtil.toSection(relLocs.createSection("exit"), exitLocation);
        }

        ConfigurationSection rulesSec = config.createSection("rules");
        rulesSec.set("allow-block-break", rules.allowBlockBreak());
        rulesSec.set("allow-block-place", rules.allowBlockPlace());
        rulesSec.set("allow-pvp", rules.allowPvP());
        rulesSec.set("keep-inventory-on-death", rules.keepInventoryOnDeath());
        rulesSec.set("allow-hunger", rules.allowHunger());
        rulesSec.set("save-and-restore-inventory", rules.saveAndRestoreInventory());
        rulesSec.set("block-ender-pearls", rules.blockEnderPearls());
        rulesSec.set("prevent-item-dropping", rules.preventItemDropping());
        rulesSec.set("clear-mob-drops", rules.clearMobDrops());

        if (!gates.isEmpty()) {
            ConfigurationSection gatesSec = config.createSection("gates");
            for (DungeonGate gate : gates) {
                gate.toSection(gatesSec.createSection(gate.getId()));
            }
        }

        if (!waves.isEmpty()) {
            ConfigurationSection wavesSec = config.createSection("waves");
            for (DungeonWave wave : waves) {
                wave.toSection(wavesSec.createSection(String.valueOf(wave.getWaveNumber())));
            }
        }

        if (requirementsSection != null) {
            config.set("requirements", requirementsSection);
        }
        if (rewardsSection != null) {
            config.set("rewards", rewardsSection);
        }
        if (lootChestSection != null) {
            config.set("loot-chest", lootChestSection);
        }
    }
}
