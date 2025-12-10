package io.github.hugo1307.landguard.data.models;

import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.data.types.Flag;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Entity
@Table(name = "protection_flags")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class ProtectionFlagModel implements DataModel<Long, ProtectionFlag> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "flag", nullable = false)
    private Flag flag;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        ProtectionFlagModel protectionFlagModel = (ProtectionFlagModel) o;
        return getId() != null && Objects.equals(getId(), protectionFlagModel.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }

    @Override
    public ProtectionFlag toLogicalEntity() {
        return new ProtectionFlag(id, flag, enabled);
    }
}
