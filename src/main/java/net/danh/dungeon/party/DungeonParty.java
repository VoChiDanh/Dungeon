package net.danh.dungeon.party;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;

public final class DungeonParty {

    private final UUID partyId;
    private UUID leaderUuid;
    private final Set<UUID> memberUuids = ConcurrentHashMap.newKeySet();
    private final long createdAtMillis;

    public DungeonParty(@NotNull UUID leaderUuid) {
        this.partyId = UUID.randomUUID();
        this.leaderUuid = leaderUuid;
        this.memberUuids.add(leaderUuid);
        this.createdAtMillis = System.currentTimeMillis();
    }

    @NotNull
    public UUID getPartyId() {
        return partyId;
    }

    @NotNull
    public UUID getLeaderUuid() {
        return leaderUuid;
    }

    public void setLeaderUuid(@NotNull UUID leaderUuid) {
        this.leaderUuid = leaderUuid;
    }

    public boolean isLeader(@NotNull UUID uuid) {
        return leaderUuid.equals(uuid);
    }

    public boolean hasMember(@NotNull UUID uuid) {
        return memberUuids.contains(uuid);
    }

    public boolean addMember(@NotNull UUID uuid) {
        return memberUuids.add(uuid);
    }

    public boolean removeMember(@NotNull UUID uuid) {
        return memberUuids.remove(uuid);
    }

    @NotNull
    public Set<UUID> getMemberUuids() {
        return Collections.unmodifiableSet(memberUuids);
    }

    public int getSize() {
        return memberUuids.size();
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }
}
