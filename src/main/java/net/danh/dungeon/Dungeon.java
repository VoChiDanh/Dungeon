package net.danh.dungeon;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.util.List;
import net.danh.dungeon.api.DungeonAPI;
import net.danh.dungeon.api.condition.WaveConditionRegistry;
import net.danh.dungeon.api.mob.MobProviderRegistry;
import net.danh.dungeon.api.requirement.RequirementRegistry;
import net.danh.dungeon.api.reward.RewardProviderRegistry;
import net.danh.dungeon.command.DungeonAdminCommand;
import net.danh.dungeon.command.DungeonCommand;
import net.danh.dungeon.config.ConfigManager;
import net.danh.dungeon.config.MessageManager;
import net.danh.dungeon.config.language.LanguageManager;
import net.danh.dungeon.cooldown.CooldownManager;
import net.danh.dungeon.database.DatabaseManager;
import net.danh.dungeon.database.TopManager;
import net.danh.dungeon.gui.CustomGUI;
import net.danh.dungeon.gui.GUIManager;
import net.danh.dungeon.snapshot.PlayerSnapshotManager;
import net.danh.dungeon.hook.mythic.MythicMobsHook;
import net.danh.dungeon.hook.vault.VaultHook;
import net.danh.dungeon.hook.vault.VaultRequirementProvider;
import net.danh.dungeon.hook.vault.VaultRewardProvider;
import net.danh.dungeon.instance.grid.GridSpaceManager;
import net.danh.dungeon.instance.structure.PaperStructureAdapter;
import net.danh.dungeon.instance.structure.StructureAdapter;
import net.danh.dungeon.listener.DungeonGameListener;
import net.danh.dungeon.listener.InventoryEventListener;
import net.danh.dungeon.listener.PlayerConnectionListener;
import net.danh.dungeon.manager.ArenaManager;
import net.danh.dungeon.manager.DungeonSessionManager;
import net.danh.dungeon.manager.EditorManager;
import net.danh.dungeon.party.PartyManager;
import net.danh.dungeon.provider.condition.KillAllCondition;
import net.danh.dungeon.provider.condition.ReachLocationCondition;
import net.danh.dungeon.provider.condition.SurviveTimeCondition;
import net.danh.dungeon.provider.mob.VanillaMobProvider;
import net.danh.dungeon.provider.requirement.ItemRequirementProvider;
import net.danh.dungeon.provider.requirement.PermissionRequirementProvider;
import net.danh.dungeon.provider.reward.CommandRewardProvider;
import net.danh.dungeon.provider.reward.ExpRewardProvider;
import net.danh.dungeon.provider.reward.VanillaItemRewardProvider;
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

    private ArenaManager arenaManager;
    private DungeonSessionManager sessionManager;
    private EditorManager editorManager;
    private GUIManager guiManager;
    private PlayerSnapshotManager snapshotManager;
    private PartyManager partyManager;
    private CooldownManager cooldownManager;
    private DatabaseManager databaseManager;
    private TopManager topManager;

    private VaultHook vaultHook;
    private MythicMobsHook mythicMobsHook;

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
        this.gridSpaceManager = new GridSpaceManager(this);
        this.structureAdapter = new PaperStructureAdapter(this);

        // Open API Registries
        this.mobProviderRegistry = new MobProviderRegistry(this);
        this.rewardProviderRegistry = new RewardProviderRegistry(this);
        this.requirementRegistry = new RequirementRegistry(this);
        this.waveConditionRegistry = new WaveConditionRegistry(this);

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
        this.cooldownManager = new CooldownManager(this);
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.init();
        this.topManager = new TopManager(this, databaseManager);
        this.sessionManager = new DungeonSessionManager(this);
        this.editorManager = new EditorManager(this);
        this.guiManager = new GUIManager(this);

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

        // Save cooldowns
        if (cooldownManager != null) {
            cooldownManager.save();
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

        requirementRegistry.register(new ItemRequirementProvider());
        requirementRegistry.register(new PermissionRequirementProvider());

        waveConditionRegistry.register(new KillAllCondition());
        waveConditionRegistry.register(new SurviveTimeCondition());
        waveConditionRegistry.register(new ReachLocationCondition());
    }

    private void setupHooks() {
        this.vaultHook = new VaultHook(this);
        if (vaultHook.hasEconomy()) {
            rewardProviderRegistry.register(new VaultRewardProvider(vaultHook));
            requirementRegistry.register(new VaultRequirementProvider(vaultHook));
            getComponentLogger().info(Component.text("Hooked into Vault economy for rewards & entry fee."));
        }

        this.mythicMobsHook = new MythicMobsHook(this);
    }

    private void saveDefaultArenas() {
        File arenasDir = new File(getDataFolder(), "arenas");
        if (!arenasDir.exists()) {
            arenasDir.mkdirs();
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
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();

            commands.register(
                    "dungeon",
                    "Player command for joining and browsing dungeons",
                    List.of("dg"),
                    new DungeonCommand(this)
            );

            commands.register(
                    "dungeonadmin",
                    "Administrative and editor command for Dungeon arenas",
                    List.of("dgadmin", "dga"),
                    new DungeonAdminCommand(this)
            );
        });
    }

    public void reloadAll() {
        configManager.reload();
        languageManager.reload();
        messageManager.reload();
        arenaManager.reload();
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
    public VaultHook getVaultHook() {
        return vaultHook;
    }

    @NotNull
    public MythicMobsHook getMythicMobsHook() {
        return mythicMobsHook;
    }
}
