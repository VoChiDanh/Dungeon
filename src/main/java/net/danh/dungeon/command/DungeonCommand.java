package net.danh.dungeon.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.gui.PlayerDungeonListGUI;
import net.danh.dungeon.gui.TopGUI;
import net.danh.dungeon.model.DungeonArena;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class DungeonCommand implements BasicCommand {

    private final Dungeon plugin;

    public DungeonCommand(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        CommandSender sender = stack.getSender();
        if (!(sender instanceof Player player)) {
            plugin.getLanguageManager().sendMessage(sender, "general.player-only");
            return;
        }

        if (args.length == 0) {
            new PlayerDungeonListGUI(plugin, player).open();
            return;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "join" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.join-usage");
                    return;
                }
                String arenaId = args[1].toLowerCase();
                DungeonArena arena = plugin.getArenaManager().getArena(arenaId).orElse(null);
                if (arena == null) {
                    plugin.getLanguageManager().sendMessage(player, "dungeon.not-found");
                    return;
                }
                plugin.getSessionManager().joinSession(player, arena);
            }
            case "leave" -> plugin.getSessionManager().leaveSession(player);
            case "list", "gui" -> new PlayerDungeonListGUI(plugin, player).open();
            case "top", "leaderboard" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.top-usage");
                    return;
                }
                String arenaId = args[1].toLowerCase();
                DungeonArena arena = plugin.getArenaManager().getArena(arenaId).orElse(null);
                if (arena == null) {
                    plugin.getLanguageManager().sendMessage(player, "dungeon.not-found");
                    return;
                }
                new TopGUI(plugin, player, arena).open();
            }
            case "party" -> handlePartyCommand(player, args);
            case "lang", "language" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.language-usage");
                    return;
                }
                String langCode = args[1].toLowerCase();
                plugin.getLanguageManager().setPlayerLanguageOverride(player.getUniqueId(), langCode);
                plugin.getLanguageManager().sendMessage(player, "commands.dungeon.language-changed", Map.of("lang", langCode));
            }
            default -> plugin.getLanguageManager().sendMessage(player, "commands.dungeon.usage");
        }
    }

    private void handlePartyCommand(@NotNull Player player, @NotNull String[] args) {
        if (args.length < 2) {
            plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-usage");
            return;
        }

        String sub = args[1].toLowerCase();
        switch (sub) {
            case "create" -> plugin.getPartyManager().createParty(player);
            case "invite" -> {
                if (args.length < 3) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-invite-usage");
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    plugin.getLanguageManager().sendMessage(player, "general.player-not-found", Map.of("player", args[2]));
                    return;
                }
                plugin.getPartyManager().sendInvite(player, target);
            }
            case "accept" -> plugin.getPartyManager().acceptInvite(player);
            case "kick" -> {
                if (args.length < 3) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-kick-usage");
                    return;
                }
                plugin.getPartyManager().kickMember(player, args[2]);
            }
            case "leave" -> plugin.getPartyManager().leaveParty(player);
            case "info" -> plugin.getPartyManager().sendPartyInfo(player);
            case "chat" -> {
                if (args.length < 3) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-chat-usage");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    if (i > 2) sb.append(" ");
                    sb.append(args[i]);
                }
                plugin.getPartyManager().sendPartyChat(player, sb.toString());
            }
            default -> plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-usage");
        }
    }

    @Override
    @NotNull
    public Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length <= 1) {
            String current = args.length == 1 ? args[0].toLowerCase() : "";
            for (String opt : List.of("join", "leave", "list", "gui", "lang", "party", "top")) {
                if (opt.startsWith(current)) {
                    completions.add(opt);
                }
            }
        } else if (args.length == 2) {
            String current = args[1].toLowerCase();
            if (args[0].equalsIgnoreCase("join") || args[0].equalsIgnoreCase("top") || args[0].equalsIgnoreCase("leaderboard")) {
                for (DungeonArena arena : plugin.getArenaManager().getAllArenas()) {
                    if (arena.isEnabled() && arena.getId().toLowerCase().startsWith(current)) {
                        completions.add(arena.getId());
                    }
                }
            } else if (args[0].equalsIgnoreCase("lang") || args[0].equalsIgnoreCase("language")) {
                for (String lang : List.of("en", "vi", "auto")) {
                    if (lang.startsWith(current)) {
                        completions.add(lang);
                    }
                }
            } else if (args[0].equalsIgnoreCase("party")) {
                for (String sub : List.of("create", "invite", "accept", "kick", "leave", "info", "chat")) {
                    if (sub.startsWith(current)) {
                        completions.add(sub);
                    }
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("party")) {
            String sub = args[1].toLowerCase();
            if (sub.equals("invite") || sub.equals("kick")) {
                String current = args[2].toLowerCase();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(current)) {
                        completions.add(p.getName());
                    }
                }
            }
        }
        return completions;
    }
}
