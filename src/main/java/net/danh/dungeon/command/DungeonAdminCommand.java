package net.danh.dungeon.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.constant.PluginConstants;
import net.danh.dungeon.gui.editor.ArenaListEditorGUI;
import net.danh.dungeon.model.DungeonArena;
import net.danh.dungeon.model.DungeonInstanceMode;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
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
            default -> plugin.getLanguageManager().sendMessage(sender, "commands.admin.usage");
        }
    }

    @Override
    @NotNull
    public Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length <= 1) {
            String current = args.length == 1 ? args[0].toLowerCase() : "";
            for (String opt : List.of("editor", "create", "delete", "reload", "studio", "savestudio", "resetcooldown")) {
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
