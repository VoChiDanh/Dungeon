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
    private String worldTemplate;

    private int minPlayers;
    private int maxPlayers;
    private int timeLimitSeconds;
    private int livesPerPlayer;
    private int cooldownSeconds;
    private boolean publicArena;
    private int requiredLivesToJoin;
    private int livesDeductedPerDeath;
    private int livesDeductedOnLeave;
    private int livesDeductedOnFail;
    private int livesDeductedOnClear;
    private String deathAction;
    private String outOfLivesAction;
    private int kickDelayAfterFinish;
    private boolean forceDaylightAndClearWeather;
    private boolean randomizeStages;
    private boolean cooldownOnLeave;
    private List<String> commandsOnStart;
    private List<String> commandsOnFinish;
    private List<String> commandsOnFirstFinish;

    private Location lobbyLocation;
    private Location startLocation;
    private Location exitLocation;

    private RelativeVector relativeLobby;
    private RelativeVector relativeStart;

    private DungeonRules rules;
    private final List<DungeonGate> gates;
    private final List<DungeonWave> waves;
    private final List<DungeonStage> stages;
    private final List<String> affixes;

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
        this.worldTemplate = "";

        this.minPlayers = 1;
        this.maxPlayers = 4;
        this.timeLimitSeconds = 300;
        this.livesPerPlayer = 3;
        this.cooldownSeconds = 0;
        this.publicArena = true;
        this.requiredLivesToJoin = 0;
        this.livesDeductedPerDeath = 1;
        this.livesDeductedOnLeave = 0;
        this.livesDeductedOnFail = 0;
        this.livesDeductedOnClear = 0;
        this.deathAction = "RESPAWN";
        this.outOfLivesAction = "SPECTATE";
        this.kickDelayAfterFinish = 10;
        this.forceDaylightAndClearWeather = true;
        this.randomizeStages = false;
        this.cooldownOnLeave = false;
        this.commandsOnStart = new ArrayList<>();
        this.commandsOnFinish = new ArrayList<>();
        this.commandsOnFirstFinish = new ArrayList<>();

        this.rules = DungeonRules.defaults();
        this.gates = new ArrayList<>();
        this.waves = new ArrayList<>();
        this.stages = new ArrayList<>();
        this.affixes = new ArrayList<>();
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

    @NotNull
    public String getWorldTemplate() {
        return worldTemplate != null ? worldTemplate : "";
    }

    public void setWorldTemplate(@Nullable String worldTemplate) {
        this.worldTemplate = worldTemplate != null ? worldTemplate : "";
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

    @NotNull
    public List<DungeonStage> getStages() {
        return stages;
    }

    public boolean hasStages() {
        return !stages.isEmpty();
    }

    @NotNull
    public List<String> getAffixes() {
        return affixes;
    }

    public boolean isPublicArena() {
        return publicArena;
    }

    public void setPublicArena(boolean publicArena) {
        this.publicArena = publicArena;
    }

    public int getRequiredLivesToJoin() {
        return requiredLivesToJoin;
    }

    public int getLivesDeductedPerDeath() {
        return livesDeductedPerDeath;
    }

    public int getLivesDeductedOnLeave() {
        return livesDeductedOnLeave;
    }

    public int getLivesDeductedOnFail() {
        return livesDeductedOnFail;
    }

    public int getLivesDeductedOnClear() {
        return livesDeductedOnClear;
    }

    @NotNull
    public String getDeathAction() {
        return deathAction;
    }

    @NotNull
    public String getOutOfLivesAction() {
        return outOfLivesAction;
    }

    public int getKickDelayAfterFinish() {
        return kickDelayAfterFinish;
    }

    public boolean isForceDaylightAndClearWeather() {
        return forceDaylightAndClearWeather;
    }

    public boolean isRandomizeStages() {
        return randomizeStages;
    }

    public boolean isCooldownOnLeave() {
        return cooldownOnLeave;
    }

    @NotNull
    public List<String> getCommandsOnStart() {
        return commandsOnStart;
    }

    @NotNull
    public List<String> getCommandsOnFinish() {
        return commandsOnFinish;
    }

    @NotNull
    public List<String> getCommandsOnFirstFinish() {
        return commandsOnFirstFinish;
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
        arena.worldTemplate = config.getString("world-template", "");
        arena.enabled = config.getBoolean("enabled", false);
        arena.publicArena = config.getBoolean("public", true);

        ConfigurationSection settings = config.getConfigurationSection("settings");
        if (settings != null) {
            arena.minPlayers = settings.getInt("min-players", 1);
            arena.maxPlayers = settings.getInt("max-players", 4);
            arena.timeLimitSeconds = settings.getInt("time-limit-seconds", 300);
            arena.livesPerPlayer = settings.getInt("lives-per-player", 3);
            arena.cooldownSeconds = settings.getInt("cooldown-seconds", 0);
            arena.requiredLivesToJoin = Math.max(0, settings.getInt("required-lives-to-join", 0));
            arena.livesDeductedPerDeath = Math.max(0, settings.getInt("lives-deducted-per-death", 1));
            arena.livesDeductedOnLeave = Math.max(0, settings.getInt("lives-deducted-on-leave", 0));
            arena.livesDeductedOnFail = Math.max(0, settings.getInt("lives-deducted-on-fail", 0));
            arena.livesDeductedOnClear = Math.max(0, settings.getInt("lives-deducted-on-clear", 0));
            arena.deathAction = settings.getString("death-action", "RESPAWN").toUpperCase();
            arena.outOfLivesAction = settings.getString("out-of-lives-action", "SPECTATE").toUpperCase();
            arena.kickDelayAfterFinish = Math.max(0, settings.getInt("kick-delay-after-finish", 10));
            arena.forceDaylightAndClearWeather = settings.getBoolean("force-daylight-and-clear-weather", true);
            arena.randomizeStages = settings.getBoolean("randomize-stages", false);
            arena.cooldownOnLeave = settings.getBoolean("cooldown-on-leave", false);
            ConfigurationSection cmds = settings.getConfigurationSection("commands");
            if (cmds != null) {
                arena.commandsOnStart = new ArrayList<>(cmds.getStringList("on-start"));
                arena.commandsOnFinish = new ArrayList<>(cmds.getStringList("on-finish"));
                arena.commandsOnFirstFinish = new ArrayList<>(cmds.getStringList("on-first-finish"));
            }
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

        ConfigurationSection stagesSec = config.getConfigurationSection("stages");
        if (stagesSec != null) {
            for (String stageKey : stagesSec.getKeys(false)) {
                int stageNum = 1;
                try {
                    stageNum = Integer.parseInt(stageKey);
                } catch (Exception ignored) {
                }
                DungeonStage stage = DungeonStage.fromSection(stageNum, stagesSec.getConfigurationSection(stageKey));
                if (stage != null) {
                    arena.stages.add(stage);
                }
            }
            arena.stages.sort((s1, s2) -> Integer.compare(s1.getStageNumber(), s2.getStageNumber()));
        }

        arena.requirementsSection = config.getConfigurationSection("requirements");
        arena.rewardsSection = config.getConfigurationSection("rewards");
        arena.lootChestSection = config.getConfigurationSection("loot-chest");
        arena.affixes.addAll(config.getStringList("affixes"));

        return arena;
    }

    public void saveToConfiguration(@NotNull ConfigurationSection config) {
        config.set("id", id);
        config.set("display-name", displayName);
        config.set("description", description);
        config.set("icon", icon.name());
        config.set("instance-mode", instanceMode.name());
        config.set("schematic-file", schematicFile);
        if (worldTemplate != null && !worldTemplate.isEmpty()) {
            config.set("world-template", worldTemplate);
        }
        config.set("enabled", enabled);
        config.set("public", publicArena);

        ConfigurationSection settings = config.createSection("settings");
        settings.set("min-players", minPlayers);
        settings.set("max-players", maxPlayers);
        settings.set("time-limit-seconds", timeLimitSeconds);
        settings.set("lives-per-player", livesPerPlayer);
        settings.set("cooldown-seconds", cooldownSeconds);
        settings.set("required-lives-to-join", requiredLivesToJoin);
        settings.set("lives-deducted-per-death", livesDeductedPerDeath);
        settings.set("lives-deducted-on-leave", livesDeductedOnLeave);
        settings.set("lives-deducted-on-fail", livesDeductedOnFail);
        settings.set("lives-deducted-on-clear", livesDeductedOnClear);
        settings.set("death-action", deathAction);
        settings.set("out-of-lives-action", outOfLivesAction);
        settings.set("kick-delay-after-finish", kickDelayAfterFinish);
        settings.set("force-daylight-and-clear-weather", forceDaylightAndClearWeather);
        settings.set("randomize-stages", randomizeStages);
        settings.set("cooldown-on-leave", cooldownOnLeave);
        if (!commandsOnStart.isEmpty() || !commandsOnFinish.isEmpty() || !commandsOnFirstFinish.isEmpty()) {
            ConfigurationSection cmds = settings.createSection("commands");
            cmds.set("on-start", commandsOnStart);
            cmds.set("on-finish", commandsOnFinish);
            cmds.set("on-first-finish", commandsOnFirstFinish);
        }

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

        if (!stages.isEmpty()) {
            ConfigurationSection stagesSec = config.createSection("stages");
            for (DungeonStage stage : stages) {
                ConfigurationSection stSec = stagesSec.createSection(String.valueOf(stage.getStageNumber()));
                stSec.set("chance", stage.getChance());
                ConfigurationSection actionsSec = stSec.createSection("actions");
                for (ActionDefinition def : stage.getActions()) {
                    ConfigurationSection actSec = actionsSec.createSection(def.id());
                    for (String k : def.config().getKeys(false)) {
                        actSec.set(k, def.config().get(k));
                    }
                    actSec.set("type", def.type());
                }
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
        if (!affixes.isEmpty()) {
            config.set("affixes", affixes);
        }
    }
}
