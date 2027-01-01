package net.danh.dungeon.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.constant.PluginConstants;
import net.danh.dungeon.database.TopCategory;
import net.danh.dungeon.gui.editor.ArenaListEditorGUI;
import net.danh.dungeon.lives.PlayerLivesData;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import net.danh.dungeon.model.DungeonSession;
import net.danh.dungeon.util.SinceDungeonImporter;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class DungeonAdminCommand implements BasicCommand {

    private final Dungeon plugin;

    public DungeonAdminCommand(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean canUse(@NotNull CommandSender sender) {
        return sender.hasPermission(PluginConstants.PERMISSION_ADMIN);
    }

    @Override
    public void execute(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        CommandSender sender = stack.getSender();
        if (!sender.hasPermission(PluginConstants.PERMISSION_ADMIN)) {
            plugin.getLanguageManager().sendMessage(sender, "general.no-permission");
            return;
        }

        if (args.length == 0) {
            if (sender instanceof Player player) {
                new ArenaListEditorGUI(plugin, player, 0).open();
            } else {
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            }
            return;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "editor" -> {
                if (sender instanceof Player player) {
                    new ArenaListEditorGUI(plugin, player, 0).open();
                } else {
                    plugin.getLanguageManager().sendMessage(sender, "general.player-only");
                }
            }
            case "create" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(sender, "commands.admin.create-usage");
                    return;
                }
                String id = args[1].toLowerCase();
                if (plugin.getArenaManager().getArena(id).isPresent()) {
                    plugin.getLanguageManager().sendMessage(sender, "editor.arena-created", Map.of("id", id, "mode", "ALREADY_EXISTS"));
                    return;
                }
                DungeonArena arena = new DungeonArena(id);
                if (args.length >= 3) {
                    try {
                        arena.setInstanceMode(DungeonInstanceMode.valueOf(args[2].toUpperCase()));
                    } catch (Exception ignored) {
                    }
                }
                plugin.getArenaManager().registerArena(arena);
                plugin.getLanguageManager().sendMessage(sender, "editor.arena-created", Map.of("id", id, "mode", arena.getInstanceMode().name()));
            }
            case "delete" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(sender, "commands.admin.delete-usage");
                    return;
                }
                String id = args[1].toLowerCase();
                if (plugin.getArenaManager().removeArena(id)) {
                    plugin.getLanguageManager().sendMessage(sender, "editor.arena-deleted", Map.of("id", id));
                } else {
                    plugin.getLanguageManager().sendMessage(sender, "dungeon.not-found");
                }
            }
            case "reload" -> {
                plugin.reloadAll();
                plugin.getLanguageManager().sendMessage(sender, "general.reload-success");
            }
            case "studio" -> {
                if (!(sender instanceof Player player)) {
                    plugin.getLanguageManager().sendMessage(sender, "general.player-only");
                    return;
                }
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
                    return;
                }
                DungeonArena arena = plugin.getArenaManager().getArena(args[1].toLowerCase()).orElse(null);
                if (arena == null) {
                    plugin.getLanguageManager().sendMessage(player, "dungeon.not-found");
                    return;
                }
                plugin.getEditorManager().setupStudioForAdmin(player, arena);
            }
            case "savestudio" -> {
                if (!(sender instanceof Player player)) {
                    plugin.getLanguageManager().sendMessage(sender, "general.player-only");
                    return;
                }
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
                    return;
                }
                DungeonArena arena = plugin.getArenaManager().getArena(args[1].toLowerCase()).orElse(null);
                if (arena == null) {
                    plugin.getLanguageManager().sendMessage(player, "dungeon.not-found");
                    return;
                }
                plugin.getEditorManager().saveStudioSchematic(player, arena);
            }
            case "resetcooldown" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(sender, "commands.admin.resetcooldown-usage");
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                UUID targetUuid = (target != null) ? target.getUniqueId() : null;
                if (targetUuid == null) {
                    try {
                        targetUuid = UUID.fromString(args[1]);
                    } catch (Exception ignored) {
                        plugin.getLanguageManager().sendMessage(sender, "general.player-not-found", Map.of("player", args[1]));
                        return;
                    }
                }
                String arenaId = args.length >= 3 ? args[2].toLowerCase() : null;
                plugin.getCooldownManager().resetCooldown(targetUuid, arenaId);
                String arenaDisplay = arenaId != null ? arenaId : plugin.getLanguageManager().getRawString("general.all", sender, "ALL");
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-reset",
                        Map.of("player", args[1], "arena", arenaDisplay));
            }
            case "spectate" -> handleSpectate(sender, args);
            case "getkey" -> handleGetKey(sender, args);
            case "top" -> handleTopAdmin(sender, args);
            case "lives" -> handleLivesAdmin(sender, args);
            case "givelifeitem" -> handleGiveLifeItem(sender, args);
            case "cooldown" -> handleCooldownAdmin(sender, args);
            case "givecooldownitem" -> handleGiveCooldownItem(sender, args);
            case "hologram" -> handleHologramAdmin(sender, args);
            case "import" -> handleImportAdmin(sender, args);
            case "stage" -> handleStageAdmin(sender, args);
            default -> plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
        }
    }

    private void handleSpectate(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!(sender instanceof Player admin)) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-only");
            return;
        }
        if (args.length < 2) {
            plugin.getLanguageManager().sendMessage(admin, "commands.admin.usage");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            plugin.getLanguageManager().sendMessage(admin, "general.player-not-found", Map.of("player", args[1]));
            return;
        }
        DungeonSession session = plugin.getSessionManager().getSessionByPlayer(target.getUniqueId()).orElse(null);
        if (session == null) {
            plugin.getLanguageManager().sendMessage(admin, "dungeon.not-in-game");
            return;
        }
        admin.setGameMode(GameMode.SPECTATOR);
        admin.teleport(target.getLocation());
    }

    private void handleGetKey(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!(sender instanceof Player admin)) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-only");
            return;
        }
        if (args.length < 2) {
            plugin.getLanguageManager().sendMessage(admin, "commands.admin.usage");
            return;
        }
        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Math.max(1, Integer.parseInt(args[2]));
            } catch (NumberFormatException ignored) {
            }
        }
        ItemStack keyItem = plugin.getItemFactory().createDungeonKey(args[1], amount);
        admin.getInventory().addItem(keyItem);
        plugin.getLanguageManager().sendMessage(admin, "commands.admin.key-given", Map.of("key", args[1], "amount", String.valueOf(amount)));
    }

    private void handleTopAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        String action = args[1].toLowerCase();
        if ("reset".equals(action)) {
            plugin.getTopManager().resetArenaTop(args[2]);
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.top-reset", Map.of("arena", args[2]));
        } else if ("resetplayer".equals(action)) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);
            String arenaId = args.length >= 4 ? args[3] : null;
            plugin.getTopManager().resetPlayerTop(target.getUniqueId(), arenaId);
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.top-reset-player", Map.of("player", args[2]));
        }
    }

    private void handleLivesAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-not-found", Map.of("player", args[1]));
            return;
        }
        String action = args[2].toLowerCase();
        int amount = 0;
        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[3]);
            } catch (NumberFormatException ignored) {
            }
        }
        UUID uuid = target.getUniqueId();
        switch (action) {
            case "add" -> plugin.getLivesManager().addLives(uuid, amount);
            case "reduce" -> plugin.getLivesManager().reduceLives(uuid, amount);
            case "set" -> plugin.getLivesManager().setLives(uuid, amount);
            case "addmax" -> plugin.getLivesManager().addMaxLives(uuid, amount);
            case "setregenamount" -> plugin.getLivesManager().setRegenAmount(uuid, amount);
            case "setregeninterval" -> plugin.getLivesManager().setRegenInterval(uuid, amount);
            case "resetregen" -> plugin.getLivesManager().resetRegen(uuid);
            default -> {
            }
        }
        if (!isSilent(args)) {
            PlayerLivesData data = plugin.getLivesManager().getOrCreateCached(uuid);
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.lives-updated", Map.of(
                    "player", target.getName(),
                    "lives", String.valueOf(data.getLives()),
                    "max", String.valueOf(data.getMaxLives())
            ));
        }
    }

    private void handleGiveLifeItem(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 2) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-not-found", Map.of("player", args[1]));
            return;
        }
        int amount = args.length >= 3 && !"-s".equalsIgnoreCase(args[2]) ? parsePositiveInt(args[2], 1) : 1;
        target.getInventory().addItem(plugin.getItemFactory().createLifeCrystal(amount));
        if (!isSilent(args)) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.life-item-given",
                    Map.of("player", target.getName(), "amount", String.valueOf(amount)));
        }
    }

    private boolean isSilent(@NotNull String[] args) {
        for (String arg : args) {
            if ("-s".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private void handleCooldownAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        String action = args[1].toLowerCase();
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-not-found", Map.of("player", args[2]));
            return;
        }
        switch (action) {
            case "check" -> {
                if (args.length < 4) return;
                long rem = plugin.getCooldownManager().getRemainingCooldownSeconds(target.getUniqueId(), args[3]);
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-check", Map.of(
                        "player", target.getName(),
                        "arena", args[3],
                        "time", TextUtil.formatTime((int) rem)
                ));
            }
            case "reset" -> {
                if (args.length < 4) return;
                plugin.getCooldownManager().resetCooldown(target.getUniqueId(), args[3]);
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-reset",
                        Map.of("player", target.getName(), "arena", args[3]));
            }
            case "resetall" -> {
                plugin.getCooldownManager().resetAllCooldowns(target.getUniqueId());
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-reset",
                        Map.of("player", target.getName(), "arena", "ALL"));
            }
            case "reduce" -> {
                if (args.length < 4) return;
                int sec = parsePositiveInt(args[3], 60);
                plugin.getCooldownManager().reduceAllCooldowns(target.getUniqueId(), sec);
                plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-reduced",
                        Map.of("player", target.getName(), "seconds", String.valueOf(sec)));
            }
            default -> {
            }
        }
    }

    private void handleGiveCooldownItem(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        String type = args[1].toLowerCase();
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-not-found", Map.of("player", args[2]));
            return;
        }
        int amount = args.length >= 4 ? parsePositiveInt(args[3], 1) : 1;
        if ("reset".equals(type)) {
            target.getInventory().addItem(plugin.getItemFactory().createCooldownResetTicket(amount));
        } else if ("reduce".equals(type)) {
            int seconds = args.length >= 5 ? parsePositiveInt(args[4], 300) : 300;
            target.getInventory().addItem(plugin.getItemFactory().createCooldownReduceTicket(seconds, amount));
        }
        plugin.getLanguageManager().sendMessage(sender, "commands.admin.cooldown-item-given",
                Map.of("player", target.getName(), "amount", String.valueOf(amount)));
    }

    private void handleHologramAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!(sender instanceof Player admin)) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-only");
            return;
        }
        if (args.length < 2) {
            plugin.getLanguageManager().sendMessage(admin, "commands.admin.usage");
            return;
        }
        String action = args[1].toLowerCase();
        switch (action) {
            case "create" -> {
                if (args.length < 4) return;
                TopCategory cat = TopCategory.fromKey(args[3]);
                if (cat == null) return;
                String id = plugin.getHologramManager().createHologram(args[2], cat, admin.getLocation());
                plugin.getLanguageManager().sendMessage(admin, "commands.admin.hologram-created", Map.of("id", id));
            }
            case "move" -> {
                if (args.length < 3) return;
                if (plugin.getHologramManager().moveHologram(args[2], admin.getLocation())) {
                    plugin.getLanguageManager().sendMessage(admin, "commands.admin.hologram-moved", Map.of("id", args[2]));
                }
            }
            case "delete" -> {
                if (args.length < 3) return;
                if (plugin.getHologramManager().deleteHologram(args[2])) {
                    plugin.getLanguageManager().sendMessage(admin, "commands.admin.hologram-deleted", Map.of("id", args[2]));
                }
            }
            default -> {
            }
        }
    }

    private void handleImportAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 2 || !"sincedungeon".equalsIgnoreCase(args[1])) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        File sourceDir = new File(plugin.getDataFolder().getParentFile(), "SinceDungeon/dungeons");
        int count = SinceDungeonImporter.importFromFolder(plugin, sourceDir);
        plugin.getArenaManager().reload();
        plugin.getLanguageManager().sendMessage(sender, "commands.admin.import-success", Map.of("count", String.valueOf(count)));
    }

    private void handleStageAdmin(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 4 || !"insert".equalsIgnoreCase(args[1])) {
            plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
            return;
        }
        String arenaId = args[2].toLowerCase();
        int position = parsePositiveInt(args[3], 1);
        File file = new File(plugin.getDataFolder(), "arenas/" + arenaId + ".yml");
        if (!file.exists()) {
            plugin.getLanguageManager().sendMessage(sender, "dungeon.not-found");
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection stagesSec = cfg.getConfigurationSection("stages");
        TreeMap<Integer, Object> shifted = new TreeMap<>();
        if (stagesSec != null) {
            for (String key : stagesSec.getKeys(false)) {
                try {
                    int num = Integer.parseInt(key);
                    int newNum = (num >= position) ? num + 1 : num;
                    shifted.put(newNum, stagesSec.get(key));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        cfg.set("stages", null);
        for (Map.Entry<Integer, Object> entry : shifted.entrySet()) {
            cfg.set("stages." + entry.getKey(), entry.getValue());
        }
        cfg.set("stages." + position + ".chance", 100.0);
        cfg.createSection("stages." + position + ".actions");
        try {
            cfg.save(file);
            plugin.getArenaManager().reload();
        } catch (IOException ignored) {
        }
        plugin.getLanguageManager().sendMessage(sender, "commands.admin.stage-inserted",
                Map.of("arena", arenaId, "stage", String.valueOf(position)));
    }

    private int parsePositiveInt(@NotNull String raw, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(raw));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Override
    @NotNull
    public Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length <= 1) {
            String current = args.length == 1 ? args[0].toLowerCase() : "";
            for (String opt : List.of("editor", "create", "delete", "reload", "studio", "savestudio",
                    "resetcooldown", "spectate", "getkey", "top", "lives", "givelifeitem", "cooldown", "givecooldownitem",
                    "hologram", "import", "stage")) {
                if (opt.startsWith(current)) {
                    completions.add(opt);
                }
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("delete") || args[0].equalsIgnoreCase("studio") || args[0].equalsIgnoreCase("savestudio"))) {
            String current = args[1].toLowerCase();
            for (DungeonArena arena : plugin.getArenaManager().getAllArenas()) {
                if (arena.getId().toLowerCase().startsWith(current)) {
                    completions.add(arena.getId());
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("resetcooldown")) {
            String current = args[1].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(current)) {
                    completions.add(p.getName());
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("resetcooldown")) {
            String current = args[2].toLowerCase();
            for (DungeonArena arena : plugin.getArenaManager().getAllArenas()) {
                if (arena.getId().toLowerCase().startsWith(current)) {
                    completions.add(arena.getId());
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("create")) {
            String current = args[2].toLowerCase();
            for (String opt : List.of("WORLD_BASED", "SCHEMATIC_BASED")) {
                if (opt.toLowerCase().startsWith(current)) {
                    completions.add(opt);
                }
            }
        }
        return completions;
    }
}
