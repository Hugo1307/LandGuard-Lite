package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.LandPermission;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class AccessService implements DomainService {

    private final LandService landService;
    private final AccessGroupDataService accessGroupDataService;

    @Inject
    public AccessService(LandService landService, AccessGroupDataService accessGroupDataService) {
        this.landService = landService;
        this.accessGroupDataService = accessGroupDataService;
    }

    /**
     * Get an access group of a land by its name.
     *
     * @param land      the land to get the access group from
     * @param groupName the name of the access group
     * @return an {@link Optional} containing the access group if found, empty otherwise
     */
    public Optional<AccessGroup> getAccessGroupByName(Land land, String groupName) {
        return land.getAccessGroups().stream()
                .filter(a -> a.getName().equalsIgnoreCase(groupName))
                .findFirst();
    }

    /**
     * Add a permission to an access group of a land.
     *
     * @param accessGroup the access group to add the permission to
     * @param permission  the permission to add
     * @return true if the permission was added, false otherwise
     */
    public boolean addPermissionToGroup(AccessGroup accessGroup, LandPermission permission) {
        // If the permission is already in the access group, return false
        if (accessGroup.getPermissions().contains(permission)) {
            return false;
        }
        accessGroup.getPermissions().add(permission);
        return true;
    }

    /**
     * Remove a permission from an access group of a land.
     *
     * @param accessGroup the access group to remove the permission from
     * @param permission  the permission to remove
     * @return true if the permission was removed, false otherwise
     */
    public boolean removePermissionFromGroup(AccessGroup accessGroup, LandPermission permission) {
        if (!accessGroup.getPermissions().contains(permission)) {
            return false;
        }
        accessGroup.getPermissions().remove(permission);
        return true;
    }

    /**
     * Check if a land's access group contains a specific permission.
     *
     * @param land       the land to check
     * @param groupName  the name of the access group
     * @param permission the permission to check
     * @return true if the access group contains the permission, false otherwise
     */
    public boolean containsPermission(Land land, String groupName, LandPermission permission) {
        return getAccessGroupByName(land, groupName).map(group -> group.getPermissions().contains(permission))
                .orElse(false);
    }

    /**
     * Check if a player has permission to perform an operation on a land.
     *
     * <p>
     * It uses permissions configured in access groups to do this check.
     *
     * @param player    the player to check
     * @param landId    the id of the land to check
     * @param operation the operation to check
     * @return true if the player has permission, false otherwise
     */
    public boolean hasPermission(Player player, Long landId, LandPermission operation) {
        Optional<Land> land = landService.getLandById(landId);
        return land.filter(value -> hasPermission(player, value, operation)).isPresent();
    }

    /**
     * Check if a player has permission to perform an operation on a land.
     *
     * <p>
     * It uses permissions configured in access groups to do this check.
     *
     * @param player    the player to check
     * @param land      the land to check
     * @param operation the operation to check
     * @return true if the player has permission, false otherwise
     */
    public boolean hasPermission(Player player, Land land, LandPermission operation) {
        // If the player is the owner of the land, they have permission to do everything.
        if (player.getUniqueId().equals(land.getOwnerId())) {
            return true;
        }

        return land.getMembers().stream()
                .filter(member -> member.getPlayerId().equals(player.getUniqueId()))
                .findFirst()
                .map(member -> member.getAccessGroup().getPermissions().contains(operation))
                .orElse(false);
    }

    /**
     * Get all lands that a player has permission to perform an operation on.
     *
     * @param player     the player to check
     * @param permission the permission to check
     * @return a set of lands that the player has permission to perform the operation on
     */
    public Set<Land> getLandsWithPermission(Player player, LandPermission permission) {
        return landService.getAllLands().stream()
                .filter(land -> hasPermission(player, land, permission))
                .collect(Collectors.toSet());
    }

    /**
     * Get all lands that a player is member of.
     *
     * @param player the player to check
     * @return a set of lands that the player is member of
     */
    public Set<Land> getAccessibleLands(Player player) {
        return Stream.concat(landService.getAllLands().stream()
                                .filter(land -> land.getMembers().stream().anyMatch(member -> member.getPlayerId().equals(player.getUniqueId()))),
                        landService.getPlayerOwnedLands(player.getUniqueId()).stream())
                .collect(Collectors.toSet());
    }

    /**
     * Check if a land is accessible by a player.
     *
     * @param land   the land to check
     * @param player the player to check
     * @return true if the land is accessible by the player, false otherwise
     */
    public boolean isLandAccessible(Land land, Player player) {
        return getAccessibleLands(player).stream().anyMatch(l -> l.getId().equals(land.getId()));
    }

    /**
     * Update an existing access group in the database.
     *
     * @param accessGroup the access group to persist
     * @return a {@link CompletableFuture} that completes when the operation is done
     */
    public CompletableFuture<Void> updateAccessGroup(AccessGroup accessGroup) {
        return accessGroupDataService.update(accessGroup);
    }

    /**
     * Get the land's access group with the lowest access level.
     *
     * @return The land's default access group
     */
    public static AccessGroup getLandDefaultAccessGroup(Land land) {
        return getAccessGroupByLevel(land, 0).orElseThrow();
    }

    /**
     * Get the access group of a land by its level.
     *
     * @param land  the land to get the access group from
     * @param level the level of the access group
     * @return an {@link Optional} containing the access group if found, empty otherwise
     */
    public static Optional<AccessGroup> getAccessGroupByLevel(Land land, int level) {
        return land.getAccessGroups().stream()
                .filter(accessGroup -> accessGroup.getAccessLevel() == level)
                .findFirst();
    }

}
