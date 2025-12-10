package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Member;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Singleton
public class MemberService implements DomainService {

    private final LandService landService;
    private final MemberDataService memberDataService;

    @Inject
    public MemberService(LandService landService, MemberDataService memberDataService) {
        this.landService = landService;
        this.memberDataService = memberDataService;
    }

    /**
     * Check if a player is a member of a land.
     *
     * @param landId the id of the land
     * @param player the player to check
     * @return true if the player is a member of the land, false otherwise
     */
    public boolean isMember(long landId, UUID player) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        return optionalLand.map(land -> land.getMembers().stream().anyMatch(member -> member.getPlayerId().equals(player)))
                .orElseThrow(() -> new IllegalArgumentException(String.format("The land %s does not exist.", landId)));
    }

    /**
     * Add a member to a land.
     *
     * @param landId     the id of the land
     * @param playerId   the id of the player
     * @param playerName the name of the player
     * @return a {@link CompletableFuture} that returns the added member
     */
    public CompletableFuture<Member> addMember(long landId, UUID playerId, String playerName) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException(String.format("The land %s does not exist.", landId)));
        }

        Land land = optionalLand.get();
        AccessGroup defaultAccessGroup = AccessService.getLandDefaultAccessGroup(land);
        Member member = Member.createMember(defaultAccessGroup, playerId, playerName);
        land.getMembers().add(member);

        return landService.updateLand(land).thenApply(v -> member);
    }

    /**
     * Remove a member from a land.
     *
     * @param landId   the id of the land
     * @param playerId the id of the player to remove
     * @return a {@link CompletableFuture} that resolves when the member is removed
     */
    public CompletableFuture<Void> removeMember(long landId, UUID playerId) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException(String.format("The land %s does not exist.", landId)));
        }

        Land land = optionalLand.get();
        Member member = land.getMembers().stream()
                .filter(m -> m.getPlayerId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("The player %s is not a member of the land %s.", playerId, landId)));
        land.getMembers().removeIf(m -> m.getPlayerId().equals(playerId));

        return landService.updateLand(land)
                .thenRun(() -> memberDataService.deleteMember(member));
    }

    /**
     * Promotes a member of a land.
     *
     * <p>This method DOES NOT persist the changes to the database, you must call {@link #updateMember(Member)} to do so.
     *
     * @param landId the id of the land
     * @param player the player to promote
     * @return the promoted member
     */
    public Member promoteMember(long landId, UUID player) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            throw new IllegalArgumentException(String.format("The land %s does not exist.", landId));
        }

        Land land = optionalLand.get();
        Member member = land.getMembers().stream()
                .filter(m -> m.getPlayerId().equals(player))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("The player %s is not a member of the land %s.", player, landId)));
        AccessGroup nextGroup = AccessService.getAccessGroupByLevel(land, member.getAccessGroup().getAccessLevel() + 1)
                .orElseThrow(() -> new IllegalStateException("No access group found for the next level."));

        member.setAccessGroup(nextGroup);
        return member;
    }

    /**
     * Demotes a member of a land.
     *
     * <p>This method DOES NOT persist the changes to the database, you must call {@link #updateMember(Member)} to do so.
     *
     * @param landId the id of the land
     * @param player the player to demote
     * @return the demoted member
     */
    public Member demoteMember(Long landId, UUID player) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            throw new IllegalArgumentException(String.format("The land %s does not exist.", landId));
        }

        Land land = optionalLand.get();
        Member member = land.getMembers().stream()
                .filter(m -> m.getPlayerId().equals(player))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("The player %s is not a member of the land %s.", player, landId)));
        AccessGroup previousGroup = AccessService.getAccessGroupByLevel(land, member.getAccessGroup().getAccessLevel() - 1)
                .orElseThrow(() -> new IllegalStateException("No access group found for the previous level."));

        member.setAccessGroup(previousGroup);
        return member;
    }

    /**
     * Check if a player can be promoted in a land.
     *
     * @param landId the id of the land
     * @param player the player to check
     * @return true if the player can be promoted, false otherwise
     */
    public boolean canBePromoted(long landId, UUID player) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            throw new IllegalArgumentException(String.format("The land %s does not exist.", landId));
        }

        Land land = optionalLand.get();
        int maximumAccessLevel = land.getAccessGroups().stream()
                .mapToInt(AccessGroup::getAccessLevel)
                .max()
                .orElse(0);
        return land.getMembers().stream()
                .filter(member -> member.getPlayerId().equals(player))
                .allMatch(member -> member.getAccessGroup().getAccessLevel() < maximumAccessLevel);
    }

    /**
     * Check if a player can be demoted in a land.
     *
     * @param landId the id of the land
     * @param player the player to check
     * @return true if the player can be demoted, false otherwise
     */
    public boolean canBeDemoted(long landId, UUID player) {
        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            throw new IllegalArgumentException(String.format("The land %s does not exist.", landId));
        }

        Land land = optionalLand.get();
        int minimumAccessLevel = land.getAccessGroups().stream()
                .mapToInt(AccessGroup::getAccessLevel)
                .min()
                .orElse(0);
        return land.getMembers().stream()
                .filter(member -> member.getPlayerId().equals(player))
                .allMatch(member -> member.getAccessGroup().getAccessLevel() > minimumAccessLevel);
    }

    /**
     * Persists the updated member in the database.
     *
     * @param member the member to update
     * @return a {@link CompletableFuture} that resolves when the member is updated
     */
    public CompletableFuture<Void> updateMember(Member member) {
        return memberDataService.updateMember(member);
    }

}
