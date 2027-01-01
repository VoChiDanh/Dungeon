package net.danh.dungeon.party;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PartyManager {

    private final Dungeon plugin;
    private final Map<UUID, DungeonParty> parties = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerToPartyId = new ConcurrentHashMap<>();
    private final Map<UUID, PartyInvite> pendingInvites = new ConcurrentHashMap<>();

    private record PartyInvite(@NotNull UUID partyId, @NotNull UUID leaderUuid, long expiresAtMillis) {
        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMillis;
        }
    }

    public PartyManager(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    @NotNull
    public Optional<DungeonParty> getPartyByPlayer(@NotNull UUID playerUuid) {
        UUID partyId = playerToPartyId.get(playerUuid);
        if (partyId != null) {
            return Optional.ofNullable(parties.get(partyId));
        }
        return Optional.empty();
    }

    public boolean createParty(@NotNull Player player) {
        if (playerToPartyId.containsKey(player.getUniqueId())) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-already-in-party");
            return false;
        }

        DungeonParty party = new DungeonParty(player.getUniqueId());
        parties.put(party.getPartyId(), party);
        playerToPartyId.put(player.getUniqueId(), party.getPartyId());

        plugin.getMessageManager().sendMessage(player, "dungeon.party-created");
        return true;
    }

    public void sendInvite(@NotNull Player leader, @NotNull Player target) {
        DungeonParty party = getPartyByPlayer(leader.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-in-party");
            return;
        }

        if (!party.isLeader(leader.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-leader");
            return;
        }

        if (leader.getUniqueId().equals(target.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-cannot-invite-self");
            return;
        }

        if (playerToPartyId.containsKey(target.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-target-in-party", Map.of("player", target.getName()));
            return;
        }

        int maxMembers = plugin.getConfigManager().getPartyMaxMembers();
        if (party.getSize() >= maxMembers) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-max-members-reached");
            return;
        }

        long expiresAt = System.currentTimeMillis() + (plugin.getConfigManager().getPartyInviteTimeoutSeconds() * 1000L);
        pendingInvites.put(target.getUniqueId(), new PartyInvite(party.getPartyId(), leader.getUniqueId(), expiresAt));

        plugin.getMessageManager().sendMessage(leader, "dungeon.party-invite-sent", Map.of("player", target.getName()));

        Component hoverMsg = plugin.getLanguageManager().getMessage("dungeon.party-invite-hover", target, Map.of("leader", leader.getName()));
        Component inviteMsg = plugin.getLanguageManager().getMessage("dungeon.party-invite-received", target, Map.of("leader", leader.getName()))
                .clickEvent(ClickEvent.runCommand("/dungeon party accept"))
                .hoverEvent(HoverEvent.showText(hoverMsg));
        target.sendMessage(inviteMsg);
    }

    public boolean acceptInvite(@NotNull Player player) {
        if (playerToPartyId.containsKey(player.getUniqueId())) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-already-in-party");
            return false;
        }

        PartyInvite invite = pendingInvites.remove(player.getUniqueId());
        if (invite == null || invite.isExpired()) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-no-invite");
            return false;
        }

        DungeonParty party = parties.get(invite.partyId());
        if (party == null) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-disbanded");
            return false;
        }

        int maxMembers = plugin.getConfigManager().getPartyMaxMembers();
        if (party.getSize() >= maxMembers) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-max-members-reached");
            return false;
        }

        party.addMember(player.getUniqueId());
        playerToPartyId.put(player.getUniqueId(), party.getPartyId());

        broadcastPartyMessage(party, "dungeon.party-player-joined", Map.of("player", player.getName()));
        return true;
    }

    public boolean kickMember(@NotNull Player leader, @NotNull String targetName) {
        DungeonParty party = getPartyByPlayer(leader.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-in-party");
            return false;
        }

        if (!party.isLeader(leader.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-leader");
            return false;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        UUID targetUuid = (target != null) ? target.getUniqueId() : null;

        if (targetUuid == null) {
            for (UUID mUuid : party.getMemberUuids()) {
                String name = Bukkit.getOfflinePlayer(mUuid).getName();
                if (name != null && name.equalsIgnoreCase(targetName)) {
                    targetUuid = mUuid;
                    break;
                }
            }
        }

        if (targetUuid == null || !party.hasMember(targetUuid)) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-target-not-in-party", Map.of("player", targetName));
            return false;
        }

        if (targetUuid.equals(leader.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-cannot-kick-self");
            return false;
        }

        party.removeMember(targetUuid);
        playerToPartyId.remove(targetUuid);

        if (target != null) {
            plugin.getMessageManager().sendMessage(target, "dungeon.party-you-were-kicked");
        }

        broadcastPartyMessage(party, "dungeon.party-player-kicked", Map.of("player", targetName));
        return true;
    }

    public void leaveParty(@NotNull Player player) {
        DungeonParty party = getPartyByPlayer(player.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-not-in-party");
            return;
        }

        party.removeMember(player.getUniqueId());
        playerToPartyId.remove(player.getUniqueId());
        plugin.getMessageManager().sendMessage(player, "dungeon.party-left");

        if (party.getSize() <= 0) {
            parties.remove(party.getPartyId());
            return;
        }

        if (party.isLeader(player.getUniqueId())) {
            UUID nextLeaderUuid = party.getMemberUuids().iterator().next();
            party.setLeaderUuid(nextLeaderUuid);

            Player nextLeader = Bukkit.getPlayer(nextLeaderUuid);
            String unknown = plugin.getLanguageManager().getRawString("general.unknown-player", null, "Unknown");
            String nextLeaderName = (nextLeader != null) ? nextLeader.getName() : unknown;

            broadcastPartyMessage(party, "dungeon.party-leader-changed", Map.of("leader", nextLeaderName));
        } else {
            broadcastPartyMessage(party, "dungeon.party-player-left", Map.of("player", player.getName()));
        }
    }

    public void sendPartyChat(@NotNull Player player, @NotNull String message) {
        DungeonParty party = getPartyByPlayer(player.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-not-in-party");
            return;
        }

        for (UUID mUuid : party.getMemberUuids()) {
            Player member = Bukkit.getPlayer(mUuid);
            if (member != null) {
                plugin.getMessageManager().sendMessage(member, "dungeon.party-chat-format",
                        Map.of("player", player.getName(), "message", message));
            }
        }
    }

    public void sendPartyInfo(@NotNull Player player) {
        DungeonParty party = getPartyByPlayer(player.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(player, "dungeon.party-not-in-party");
            return;
        }

        Player leader = Bukkit.getPlayer(party.getLeaderUuid());
        String leaderName = (leader != null) ? leader.getName() : Bukkit.getOfflinePlayer(party.getLeaderUuid()).getName();

        plugin.getMessageManager().sendMessage(player, "dungeon.party-info-header");
        plugin.getMessageManager().sendMessage(player, "dungeon.party-info-leader", Map.of("leader", String.valueOf(leaderName)));
        plugin.getMessageManager().sendMessage(player, "dungeon.party-info-size", Map.of("size", String.valueOf(party.getSize())));

        for (UUID mUuid : party.getMemberUuids()) {
            Player member = Bukkit.getPlayer(mUuid);
            String name = (member != null) ? member.getName() : Bukkit.getOfflinePlayer(mUuid).getName();
            boolean isLead = mUuid.equals(party.getLeaderUuid());
            plugin.getMessageManager().sendMessage(player, isLead ? "dungeon.party-info-member-leader" : "dungeon.party-info-member",
                    Map.of("player", String.valueOf(name)));
        }
    }

    public void broadcastPartyMessage(@NotNull DungeonParty party, @NotNull String key, @Nullable Map<String, String> placeholders) {
        for (UUID mUuid : party.getMemberUuids()) {
            Player member = Bukkit.getPlayer(mUuid);
            if (member != null) {
                if (placeholders != null) {
                    plugin.getMessageManager().sendMessage(member, key, placeholders);
                } else {
                    plugin.getMessageManager().sendMessage(member, key);
                }
            }
        }
    }

    public boolean promoteMember(@NotNull Player leader, @NotNull String targetName) {
        DungeonParty party = getPartyByPlayer(leader.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-in-party");
            return false;
        }
        if (!party.isLeader(leader.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-leader");
            return false;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        UUID targetUuid = (target != null) ? target.getUniqueId() : null;
        if (targetUuid == null || !party.hasMember(targetUuid)) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-target-not-in-party", Map.of("player", targetName));
            return false;
        }

        party.setLeaderUuid(targetUuid);
        broadcastPartyMessage(party, "dungeon.party-leader-changed", Map.of("leader", target.getName()));
        return true;
    }

    public boolean disbandParty(@NotNull Player leader) {
        DungeonParty party = getPartyByPlayer(leader.getUniqueId()).orElse(null);
        if (party == null) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-in-party");
            return false;
        }
        if (!party.isLeader(leader.getUniqueId())) {
            plugin.getMessageManager().sendMessage(leader, "dungeon.party-not-leader");
            return false;
        }

        broadcastPartyMessage(party, "dungeon.party-disbanded", null);
        for (UUID memberUuid : party.getMemberUuids()) {
            playerToPartyId.remove(memberUuid);
        }
        parties.remove(party.getPartyId());
        return true;
    }

    public void handlePlayerQuit(@NotNull Player player) {
        pendingInvites.remove(player.getUniqueId());
        leaveParty(player);
    }
}
