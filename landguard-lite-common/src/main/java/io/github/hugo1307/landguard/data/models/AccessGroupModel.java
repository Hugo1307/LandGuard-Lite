package io.github.hugo1307.landguard.data.models;

import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.types.LandPermission;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.proxy.HibernateProxy;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "access_groups")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class AccessGroupModel implements DataModel<Long, AccessGroup> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "access_level", nullable = false)
    private Integer accessLevel;

    @ElementCollection(targetClass = LandPermission.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @Column(name = "permission")
    @CollectionTable(name = "access_groups_permissions", joinColumns = @JoinColumn(name = "access_group_id"))
    private Set<LandPermission> permissions = new LinkedHashSet<>();

    @Override
    public AccessGroup toLogicalEntity() {
        return new AccessGroup(id, name, accessLevel, permissions);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        AccessGroupModel that = (AccessGroupModel) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }
}
