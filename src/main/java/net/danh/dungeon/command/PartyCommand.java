package net.danh.dungeon.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.danh.dungeon.Dungeon;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PartyCommand implements BasicCommand {

    private final Dungeon plugin;

    public PartyCommand(@NotNull Dungeon plugin) {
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
            plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-usage");
            return;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "create" -> plugin.getPartyManager().createParty(player);
            case "invite" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-invite-usage");
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    plugin.getLanguageManager().sendMessage(player, "general.player-not-found", Map.of("player", args[1]));
                    return;
                }
                plugin.getPartyManager().sendInvite(player, target);
            }
            case "accept" -> plugin.getPartyManager().acceptInvite(player);
            case "kick" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-kick-usage");
                    return;
                }
                plugin.getPartyManager().kickMember(player, args[1]);
            }
            case "leave" -> plugin.getPartyManager().leaveParty(player);
            case "promote" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-usage");
                    return;
                }
                plugin.getPartyManager().promoteMember(player, args[1]);
            }
            case "disband" -> plugin.getPartyManager().disbandParty(player);
            case "info", "list" -> plugin.getPartyManager().sendPartyInfo(player);
            case "chat" -> {
                if (args.length < 2) {
                    plugin.getLanguageManager().sendMessage(player, "commands.dungeon.party-chat-usage");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i < args.length; i++) {
                    if (i > 1) sb.append(" ");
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
            for (String sub : List.of("create", "invite", "accept", "kick", "leave", "promote", "disband", "info", "list", "chat")) {
                if (sub.startsWith(current)) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("invite") || args[0].equalsIgnoreCase("kick") || args[0].equalsIgnoreCase("promote"))) {
            String current = args[1].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(current)) {
                    completions.add(p.getName());
                }
            }
        }
        return completions;
    }
}
