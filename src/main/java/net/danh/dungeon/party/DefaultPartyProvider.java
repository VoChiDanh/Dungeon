package net.danh.dungeon.party;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.danh.dungeon.api.party.PartyProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DefaultPartyProvider implements PartyProvider {

    private final PartyManager partyManager;

    public DefaultPartyProvider(@NotNull PartyManager partyManager) {
        this.partyManager = partyManager;
    }

    @Override
    public boolean isInParty(@NotNull UUID playerUuid) {
        return partyManager.getPartyByPlayer(playerUuid).isPresent();
    }

    @Override
    public boolean isPartyLeader(@NotNull UUID playerUuid) {
        return partyManager.getPartyByPlayer(playerUuid)
                .map(party -> party.isLeader(playerUuid))
                .orElse(false);
    }

    @Override
    @Nullable
    public UUID getPartyLeader(@NotNull UUID playerUuid) {
        return partyManager.getPartyByPlayer(playerUuid)
                .map(DungeonParty::getLeaderUuid)
                .orElse(null);
    }

    @Override
    @NotNull
    public List<UUID> getPartyMembers(@NotNull UUID playerUuid) {
        return partyManager.getPartyByPlayer(playerUuid)
                .map(party -> (List<UUID>) new ArrayList<>(party.getMemberUuids()))
                .orElseGet(() -> List.of(playerUuid));
    }

    @Override
    public boolean areInSameParty(@NotNull UUID firstUuid, @NotNull UUID secondUuid) {
        return partyManager.getPartyByPlayer(firstUuid)
                .map(party -> party.hasMember(secondUuid))
                .orElse(false);
    }
}
