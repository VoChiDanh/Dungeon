package net.danh.dungeon.api.party;

import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface PartyProvider {

    boolean isInParty(@NotNull UUID playerUuid);

    boolean isPartyLeader(@NotNull UUID playerUuid);

    @Nullable
    UUID getPartyLeader(@NotNull UUID playerUuid);

    @NotNull
    List<UUID> getPartyMembers(@NotNull UUID playerUuid);

    boolean areInSameParty(@NotNull UUID firstUuid, @NotNull UUID secondUuid);
}
