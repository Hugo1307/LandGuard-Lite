package io.github.hugo1307.landguard.data.models;

import io.github.hugo1307.landguard.data.domain.Land;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "lands")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class LandModel implements DataModel<Long, Land> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "cloud_id", unique = true)
    private UUID cloudId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "owner", nullable = false)
    private UUID owner;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "min_position_id")
    private PositionModel minPosition;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "max_position_id")
    private PositionModel maxPosition;

    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "land_id")
    private Set<MemberModel> members = new LinkedHashSet<>();

    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "land_id")
    private Set<AccessGroupModel> accessGroups = new LinkedHashSet<>();

    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "land_id")
    private Set<ProtectionFlagModel> flags = new LinkedHashSet<>();

    @CreationTimestamp
    @Column(name = "created_at")
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @Override
    public Land toLogicalEntity() {
        return new Land(id, cloudId, name, description, owner, minPosition.toLogicalEntity(), maxPosition.toLogicalEntity(),
                members.stream().map(MemberModel::toLogicalEntity).collect(Collectors.toSet()),
                accessGroups.stream().map(AccessGroupModel::toLogicalEntity).collect(Collectors.toSet()),
                flags.stream().map(ProtectionFlagModel::toLogicalEntity).collect(Collectors.toSet()),
                createdAt, updatedAt
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LandModel landModel = (LandModel) o;
        return Objects.equals(id, landModel.id) && Objects.equals(name, landModel.name) && Objects.equals(owner, landModel.owner) && Objects.equals(minPosition, landModel.minPosition) && Objects.equals(maxPosition, landModel.maxPosition) && Objects.equals(members, landModel.members);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, owner, minPosition, maxPosition, members);
    }

}
