package io.github.hugo1307.landguard.data.models;

import io.github.hugo1307.landguard.data.domain.Position;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "positions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class PositionModel implements DataModel<Long, Position> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "world", nullable = false, length = 64)
    private String world;

    @Column(name = "x")
    private Double x;

    @Column(name = "y")
    private Double y;

    @Column(name = "z")
    private Double z;

    @Override
    public Position toLogicalEntity() {
        return new Position(id, world, x, y, z);
    }

}
