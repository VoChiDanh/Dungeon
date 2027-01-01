package net.danh.dungeon;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.util.List;
import net.danh.dungeon.api.DungeonAPI;
import net.danh.dungeon.api.action.StageActionRegistry;
import net.danh.dungeon.api.affix.AffixRegistry;
import net.danh.dungeon.api.condition.WaveConditionRegistry;
import net.danh.dungeon.api.item.ItemProviderRegistry;
import net.danh.dungeon.api.mob.MobProviderRegistry;
import net.danh.dungeon.api.party.PartyProvider;
import net.danh.dungeon.api.requirement.RequirementRegistry;
import net.danh.dungeon.api.reward.RewardProviderRegistry;
import net.danh.dungeon.command.DungeonAdminCommand;
import net.danh.dungeon.command.DungeonCommand;
import net.danh.dungeon.command.PartyCommand;
import net.danh.dungeon.config.ConfigManager;
import net.danh.dungeon.config.MessageManager;
import net.danh.dungeon.config.language.LanguageManager;
import net.danh.dungeon.cooldown.CooldownManager;
import net.danh.dungeon.database.DatabaseManager;
import net.danh.dungeon.database.TopManager;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.gui.GUIManager;
import net.danh.dungeon.hologram.HologramManager;
import net.danh.dungeon.hook.discord.DiscordWebhookService;
import net.danh.dungeon.snapshot.PlayerSnapshotManager;
import net.danh.dungeon.hook.mmoitems.MMOItemRewardProvider;
import net.danh.dungeon.hook.mythic.MythicMobsHook;
import net.danh.dungeon.hook.papi.PlaceholderAPIHook;
import net.danh.dungeon.hook.papi.PlaceholderRequirementProvider;
import net.danh.dungeon.hook.vault.VaultHook;
import net.danh.dungeon.hook.vault.VaultRequirementProvider;
import net.danh.dungeon.hook.vault.VaultRewardProvider;
import net.danh.dungeon.instance.grid.GridSpaceManager;
import net.danh.dungeon.instance.structure.StructureAdapter;
import net.danh.dungeon.instance.structure.WorldEditStructureAdapter;
import net.danh.dungeon.listener.AffixListener;
import net.danh.dungeon.listener.ConsumableItemListener;
import net.danh.dungeon.listener.DungeonGameListener;
import net.danh.dungeon.listener.InventoryEventListener;
import net.danh.dungeon.listener.PlayerConnectionListener;
import net.danh.dungeon.lives.LivesManager;
import net.danh.dungeon.manager.ArenaManager;
import net.danh.dungeon.manager.DungeonSessionManager;
import net.danh.dungeon.manager.EditorManager;
import net.danh.dungeon.party.DefaultPartyProvider;
import net.danh.dungeon.party.PartyManager;
import net.danh.dungeon.util.DungeonItemFactory;
import net.danh.dungeon.provider.action.BossBattleAction;
import net.danh.dungeon.provider.action.BranchingPathAction;
import net.danh.dungeon.provider.action.BreakWallAction;
import net.danh.dungeon.provider.action.BuffAction;
import net.danh.dungeon.provider.action.CheckpointAction;
import net.danh.dungeon.provider.action.CinematicDialogueAction;
import net.danh.dungeon.provider.action.ControlZoneAction;
import net.danh.dungeon.provider.action.DamageZoneAction;
import net.danh.dungeon.provider.action.DefendCoreAction;
import net.danh.dungeon.provider.action.EscortNpcAction;
import net.danh.dungeon.provider.action.GiveItemAction;
import net.danh.dungeon.provider.action.JumpStageAction;
import net.danh.dungeon.provider.action.LeverPuzzleAction;
import net.danh.dungeon.provider.action.LootChestAction;
import net.danh.dungeon.provider.action.MythicWaveAction;
import net.danh.dungeon.provider.action.NpcInteractionAction;
import net.danh.dungeon.provider.action.PlaySoundAction;
import net.danh.dungeon.provider.action.ProjectileTrapAction;
import net.danh.dungeon.provider.action.RandomWaveAction;
import net.danh.dungeon.provider.action.ReachLocationAction;
import net.danh.dungeon.provider.action.SpawnWaveAction;
import net.danh.dungeon.provider.action.TeleportAction;
import net.danh.dungeon.provider.action.UnlockDoorAction;
import net.danh.dungeon.provider.affix.VampiricAffix;
import net.danh.dungeon.provider.affix.VolcanicAffix;
import net.danh.dungeon.provider.condition.KillAllCondition;
import net.danh.dungeon.provider.condition.ReachLocationCondition;
import net.danh.dungeon.provider.condition.SurviveTimeCondition;
import net.danh.dungeon.provider.mob.VanillaMobProvider;
import net.danh.dungeon.provider.requirement.ItemRequirementProvider;
import net.danh.dungeon.provider.requirement.PermissionRequirementProvider;
import net.danh.dungeon.provider.reward.CommandRewardProvider;
import net.danh.dungeon.provider.reward.CooldownItemRewardProvider;
import net.danh.dungeon.provider.reward.ExpRewardProvider;
import net.danh.dungeon.provider.reward.LifeItemRewardProvider;
import net.danh.dungeon.provider.reward.VanillaItemRewardProvider;
import net.danh.dungeon.reward.RewardRollManager;
import net.danh.dungeon.world.WorldInstanceManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class Dungeon extends JavaPlugin {

    private ConfigManager configManager;
    private LanguageManager languageManager;
    private MessageManager messageManager;

    private WorldInstanceManager worldInstanceManager;
    private GridSpaceManager gridSpaceManager;
    private StructureAdapter structureAdapter;

    private MobProviderRegistry mobProviderRegistry;
    private RewardProviderRegistry rewardProviderRegistry;
    private RequirementRegistry requirementRegistry;
    private WaveConditionRegistry waveConditionRegistry;
    private StageActionRegistry stageActionRegistry;
    private AffixRegistry affixRegistry;
    private ItemProviderRegistry itemProviderRegistry;

    private ArenaManager arenaManager;
    private DungeonSessionManager sessionManager;
    private EditorManager editorManager;
    private GUIManager guiManager;
    private PlayerSnapshotManager snapshotManager;
    private PartyManager partyManager;
    private PartyProvider partyProvider;
    private CooldownManager cooldownManager;
    private DatabaseManager databaseManager;
    private TopManager topManager;
    private LivesManager livesManager;
    private DungeonItemFactory itemFactory;
    private RewardRollManager rewardRollManager;
    private HologramManager hologramManager;
    private DiscordWebhookService discordWebhookService;

    private VaultHook vaultHook;
    private MythicMobsHook mythicMobsHook;
    private PlaceholderAPIHook placeholderAPIHook;

    @Override
    public void onEnable() {
        // Initialize Open API Entrypoint
        DungeonAPI.setPlugin(this);

        // Configs
        this.configManager = new ConfigManager(this);
        this.languageManager = new LanguageManager(this);
        this.messageManager = new MessageManager(this);

        // World & Instance engines
        this.worldInstanceManager = new WorldInstanceManager(this);
        this.worldInstanceManager.cleanupLeftoverSessionWorlds();
        this.gridSpaceManager = new GridSpaceManager(this);
        this.structureAdapter = new WorldEditStructureAdapter(this);

        // Open API Registries
        this.mobProviderRegistry = new MobProviderRegistry(this);
        this.rewardProviderRegistry = new RewardProviderRegistry(this);
        this.requirementRegistry = new RequirementRegistry(this);
        this.waveConditionRegistry = new WaveConditionRegistry(this);
        this.stageActionRegistry = new StageActionRegistry(this);
        this.affixRegistry = new AffixRegistry(this);
        this.itemProviderRegistry = new ItemProviderRegistry(this);

        // Register built-in providers
        registerBuiltInProviders();

        // Register external hooks
        setupHooks();

        // Save default arena templates if needed
        saveDefaultArenas();

        // Core Managers
        this.arenaManager = new ArenaManager(this);
        this.snapshotManager = new PlayerSnapshotManager(this);
        this.partyManager = new PartyManager(this);
        this.partyProvider = new DefaultPartyProvider(partyManager);
        this.cooldownManager = new CooldownManager(this);
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.init();
        this.topManager = new TopManager(this, databaseManager);
        this.livesManager = new LivesManager(this, databaseManager);
        this.itemFactory = new DungeonItemFactory(this);
        this.rewardRollManager = new RewardRollManager(this);
        this.hologramManager = new HologramManager(this);
        this.discordWebhookService = new DiscordWebhookService(this);
        this.sessionManager = new DungeonSessionManager(this);
        this.editorManager = new EditorManager(this);
        this.guiManager = new GUIManager(this);

        // Register PlaceholderAPI after managers are ready
        this.placeholderAPIHook = new PlaceholderAPIHook(this);
        if (this.placeholderAPIHook.isEnabled()) {
            requirementRegistry.register(new PlaceholderRequirementProvider(this));
        }

        // Event Listeners
        registerListeners();

        // Paper Native Commands
        registerCommands();

        getComponentLogger().info(Component.text("Dungeon plugin has been enabled successfully!"));
    }

    @Override
    public void onDisable() {
        // Close open CustomGUIs to prevent dupes
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof CustomGUI) {
                player.closeInventory();
            }
        }

        // Shutdown session manager and tasks
        if (sessionManager != null) {
            sessionManager.shutdown();
        }

        // Save cooldowns and lives
        if (cooldownManager != null) {
            cooldownManager.save();
        }
        if (livesManager != null) {
            livesManager.saveAll();
        }

        // Unregister PlaceholderAPI & shutdown holograms
        if (placeholderAPIHook != null) {
            placeholderAPIHook.unregister();
        }
        if (hologramManager != null) {
            hologramManager.shutdown();
        }

        // Close database connections
        if (databaseManager != null) {
            databaseManager.close();
        }

        getComponentLogger().info(Component.text("Dungeon plugin has been disabled successfully!"));
    }

    private void registerBuiltInProviders() {
        mobProviderRegistry.register(new VanillaMobProvider(this));

        rewardProviderRegistry.register(new VanillaItemRewardProvider());
        rewardProviderRegistry.register(new CommandRewardProvider());
        rewardProviderRegistry.register(new ExpRewardProvider());
        rewardProviderRegistry.register(new LifeItemRewardProvider(this));
        rewardProviderRegistry.register(new CooldownItemRewardProvider(this, false));
        rewardProviderRegistry.register(new CooldownItemRewardProvider(this, true));

        affixRegistry.register(new VolcanicAffix(this));
        affixRegistry.register(new VampiricAffix(this));

        requirementRegistry.register(new ItemRequirementProvider());
        requirementRegistry.register(new PermissionRequirementProvider());

        waveConditionRegistry.register(new KillAllCondition());
        waveConditionRegistry.register(new SurviveTimeCondition());
        waveConditionRegistry.register(new ReachLocationCondition());

        // 23 Built-in Stage Actions
        stageActionRegistry.register(new ReachLocationAction());
        stageActionRegistry.register(new TeleportAction());
        stageActionRegistry.register(new CheckpointAction());
        stageActionRegistry.register(new JumpStageAction());
        stageActionRegistry.register(new BranchingPathAction());
        stageActionRegistry.register(new BuffAction());
        stageActionRegistry.register(new GiveItemAction());
        stageActionRegistry.register(new PlaySoundAction());
        stageActionRegistry.register(new SpawnWaveAction());
        stageActionRegistry.register(new MythicWaveAction());
        stageActionRegistry.register(new RandomWaveAction());
        stageActionRegistry.register(new BossBattleAction());
        stageActionRegistry.register(new UnlockDoorAction());
        stageActionRegistry.register(new BreakWallAction());
        stageActionRegistry.register(new LeverPuzzleAction());
        stageActionRegistry.register(new LootChestAction());
        stageActionRegistry.register(new ControlZoneAction());
        stageActionRegistry.register(new DamageZoneAction());
        stageActionRegistry.register(new ProjectileTrapAction());
        stageActionRegistry.register(new DefendCoreAction());
        stageActionRegistry.register(new EscortNpcAction());
        stageActionRegistry.register(new NpcInteractionAction());
        stageActionRegistry.register(new CinematicDialogueAction());
    }

    private void setupHooks() {
        this.vaultHook = new VaultHook(this);
        if (vaultHook.hasEconomy()) {
            rewardProviderRegistry.register(new VaultRewardProvider(vaultHook));
            requirementRegistry.register(new VaultRequirementProvider(vaultHook));
            getComponentLogger().info(Component.text("Hooked into Vault economy for rewards & entry fee."));
        }

        this.mythicMobsHook = new MythicMobsHook(this);
        if (Bukkit.getPluginManager().isPluginEnabled("MMOItems")) {
            rewardProviderRegistry.register(new MMOItemRewardProvider());
            getComponentLogger().info(Component.text("Hooked into MMOItems for rewards."));
        }
    }

    private void saveDefaultArenas() {
        File arenasDir = new File(getDataFolder(), "arenas");
        boolean firstInstall = !arenasDir.exists();
        if (firstInstall) {
            arenasDir.mkdirs();
        }
        boolean regen = configManager.getRawConfig().getBoolean("general.regenerate-default-templates", false);
        if (!firstInstall && !regen) {
            return;
        }
        File zombieCrypt = new File(arenasDir, "zombie_crypt.yml");
        if (!zombieCrypt.exists()) {
            saveResource("arenas/zombie_crypt.yml", false);
        }
        File catacomb = new File(arenasDir, "catacomb_schematic.yml");
        if (!catacomb.exists()) {
            saveResource("arenas/catacomb_schematic.yml", false);
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new InventoryEventListener(), this);
        pm.registerEvents(new DungeonGameListener(this), this);
        pm.registerEvents(new PlayerConnectionListener(this), this);
        pm.registerEvents(new ConsumableItemListener(this), this);
        pm.registerEvents(new AffixListener(this), this);
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();
            var cfg = configManager.getRawConfig();

            String dgRoot = cfg.getString("commands.dungeon", "dungeon");
            List<String> dgAliases = cfg.getStringList("commands.dungeon-aliases");
            if (dgAliases.isEmpty()) dgAliases = List.of("dg");

            String adminRoot = cfg.getString("commands.admin", "dungeonadmin");
            List<String> adminAliases = cfg.getStringList("commands.admin-aliases");
            if (adminAliases.isEmpty()) adminAliases = List.of("dgadmin", "dga");

            commands.register(
                    dgRoot,
                    "Player command for joining and browsing dungeons",
                    dgAliases,
                    new DungeonCommand(this)
            );

            commands.register(
                    adminRoot,
                    "Administrative and editor command for Dungeon arenas",
                    adminAliases,
                    new DungeonAdminCommand(this)
            );

            if (cfg.getBoolean("commands.standalone-party-enabled", true)) {
                String partyRoot = cfg.getString("commands.party", "party");
                List<String> partyAliases = cfg.getStringList("commands.party-aliases");
                if (partyAliases.isEmpty()) partyAliases = List.of("p", "pt");
                commands.register(
                        partyRoot,
                        "Party management command for dungeons",
                        partyAliases,
                        new PartyCommand(this)
                );
            }
        });
    }

    public void reloadAll() {
        configManager.reload();
        languageManager.reload();
        messageManager.reload();
        arenaManager.reload();
        if (hologramManager != null) {
            hologramManager.reload();
        }
    }

    @NotNull
    public ConfigManager getConfigManager() {
        return configManager;
    }

    @NotNull
    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    @NotNull
    public MessageManager getMessageManager() {
        return messageManager;
    }

    @NotNull
    public WorldInstanceManager getWorldInstanceManager() {
        return worldInstanceManager;
    }

    @NotNull
    public GridSpaceManager getGridSpaceManager() {
        return gridSpaceManager;
    }

    @NotNull
    public StructureAdapter getStructureAdapter() {
        return structureAdapter;
    }

    @NotNull
    public MobProviderRegistry getMobProviderRegistry() {
        return mobProviderRegistry;
    }

    @NotNull
    public RewardProviderRegistry getRewardProviderRegistry() {
        return rewardProviderRegistry;
    }

    @NotNull
    public RequirementRegistry getRequirementRegistry() {
        return requirementRegistry;
    }

    @NotNull
    public WaveConditionRegistry getWaveConditionRegistry() {
        return waveConditionRegistry;
    }

    @NotNull
    public StageActionRegistry getStageActionRegistry() {
        return stageActionRegistry;
    }

    @NotNull
    public AffixRegistry getAffixRegistry() {
        return affixRegistry;
    }

    @NotNull
    public ItemProviderRegistry getItemProviderRegistry() {
        return itemProviderRegistry;
    }

    @NotNull
    public RewardRollManager getRewardRollManager() {
        return rewardRollManager;
    }

    @NotNull
    public HologramManager getHologramManager() {
        return hologramManager;
    }

    @NotNull
    public DiscordWebhookService getDiscordWebhookService() {
        return discordWebhookService;
    }

    @NotNull
    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    @NotNull
    public DungeonSessionManager getSessionManager() {
        return sessionManager;
    }

    @NotNull
    public EditorManager getEditorManager() {
        return editorManager;
    }

    @NotNull
    public GUIManager getGuiManager() {
        return guiManager;
    }

    @NotNull
    public PlayerSnapshotManager getSnapshotManager() {
        return snapshotManager;
    }

    @NotNull
    public PartyManager getPartyManager() {
        return partyManager;
    }

    @NotNull
    public PartyProvider getPartyProvider() {
        return partyProvider;
    }

    public void setPartyProvider(@NotNull PartyProvider partyProvider) {
        this.partyProvider = partyProvider;
    }

    @NotNull
    public PlaceholderAPIHook getPlaceholderAPIHook() {
        return placeholderAPIHook;
    }

    @NotNull
    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    @NotNull
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    @NotNull
    public TopManager getTopManager() {
        return topManager;
    }

    @NotNull
    public LivesManager getLivesManager() {
        return livesManager;
    }

    @NotNull
    public DungeonItemFactory getItemFactory() {
        return itemFactory;
    }

    @NotNull
    public VaultHook getVaultHook() {
        return vaultHook;
    }

    @NotNull
    public MythicMobsHook getMythicMobsHook() {
        return mythicMobsHook;
    }
}
