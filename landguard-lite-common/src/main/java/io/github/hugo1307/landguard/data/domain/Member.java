package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.MemberModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class Member implements LogicalEntity<MemberModel> {

    private Long id;
    private AccessGroup accessGroup;
    private UUID playerId;
    private String lastKnownName;
    private Timestamp since;

    public static Member createMember(AccessGroup accessGroup, UUID playerId, String lastKnownName) {
        return new Member(null, accessGroup, playerId, lastKnownName, Timestamp.from(Instant.now()));
    }

    /**
     * Get the player associated with this member.
     *
     * @return The player associated with this member.
     */
    public OfflinePlayer getPlayer() {
        return Bukkit.getOfflinePlayer(playerId);
    }

    @Override
    public MemberModel toDataModel() {
        return new MemberModel(id, accessGroup.toDataModel(), playerId, lastKnownName, since);
    }

}
