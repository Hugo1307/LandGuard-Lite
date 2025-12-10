package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.LandModel;
import dev.hugog.minesphere.sdk.core.entities.domain.Player;
import dev.hugog.minesphere.sdk.core.entities.domain.Terrain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.sql.Timestamp;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Land implements LogicalEntity<LandModel>, Cloneable {

    private Long id;
    private UUID cloudId;
    private String name;
    private String description;
    private UUID ownerId;
    private Position minPosition;
    private Position maxPosition;
    private Set<Member> members;
    private Set<AccessGroup> accessGroups;
    private Set<ProtectionFlag> flags;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Position getCenter() {
        return new Position(minPosition.getWorld(),
                (minPosition.getX() + maxPosition.getX()) / 2,
                (minPosition.getY() + maxPosition.getY()) / 2,
                (minPosition.getZ() + maxPosition.getZ()) / 2
        );
    }

    public boolean intersects(Land other) {
        if (!minPosition.getWorld().equals(other.minPosition.getWorld()) || !maxPosition.getWorld().equals(other.maxPosition.getWorld())) {
            return false; // Lands are in different worlds
        }
        return minPosition.getX() <= other.maxPosition.getX() && maxPosition.getX() >= other.minPosition.getX() &&
                minPosition.getY() <= other.maxPosition.getY() && maxPosition.getY() >= other.minPosition.getY() &&
                minPosition.getZ() <= other.maxPosition.getZ() && maxPosition.getZ() >= other.minPosition.getZ();
    }

    public boolean contains(Position position) {
        if (!position.getWorld().equals(minPosition.getWorld()) || !position.getWorld().equals(maxPosition.getWorld())) {
            return false; // Position is in a different world
        }
        return position.getX() >= minPosition.getX() && position.getX() <= maxPosition.getX() &&
                position.getY() >= minPosition.getY() && position.getY() <= maxPosition.getY() &&
                position.getZ() >= minPosition.getZ() && position.getZ() <= maxPosition.getZ();
    }

    public OfflinePlayer getOfflineOwner() {
        return Bukkit.getOfflinePlayer(ownerId);
    }

    public String getOwnerName() {
        OfflinePlayer ownerOfflinePlayer = getOfflineOwner();
        if (ownerOfflinePlayer.hasPlayedBefore()) {
            return ownerOfflinePlayer.getName();
        } else {
            return ownerId.toString();
        }
    }

    public double getArea() {
        return (maxPosition.getX() - minPosition.getX()) * (maxPosition.getZ() - minPosition.getZ());
    }

    public double getVolume() {
        return (maxPosition.getX() - minPosition.getX()) * (maxPosition.getY() - minPosition.getY()) * (maxPosition.getZ() - minPosition.getZ());
    }

    public Terrain toTerrain() {
        return Terrain.builder()
                .id(cloudId)
                .internalId(id.intValue())
                .name(name)
                .description(description)
                .owner(new Player(getOwnerName(), ownerId))
                .minPosition(minPosition.toSdkPosition())
                .maxPosition(maxPosition.toSdkPosition())
                .createdAt(createdAt.getTime())
                .updatedAt(updatedAt.getTime())
                .build();
    }

    @Override
    public LandModel toDataModel() {
        return new LandModel(id, cloudId, name, description, ownerId, minPosition.toDataModel(), maxPosition.toDataModel(),
                members.stream().map(Member::toDataModel).collect(Collectors.toSet()),
                accessGroups.stream().map(AccessGroup::toDataModel).collect(Collectors.toSet()),
                flags.stream().map(ProtectionFlag::toDataModel).collect(Collectors.toSet()),
                createdAt, updatedAt
        );
    }

    /**
     * Clones the land object.
     *
     * <p>
     * <b>IMPORTANT</b>: The members and access groups are not cloned, they are just copied.
     *
     * @return The cloned land object
     */
    @Override
    public Land clone() throws CloneNotSupportedException {
        Land land = (Land) super.clone();
        land.setMinPosition(minPosition.clone());
        land.setMaxPosition(maxPosition.clone());
        land.setMembers(members);
        land.setAccessGroups(accessGroups);
        land.setFlags(flags);
        return land;
    }

}
