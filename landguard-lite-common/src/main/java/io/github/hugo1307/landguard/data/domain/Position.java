package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.PositionModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.Location;

@Data
@AllArgsConstructor
public class Position implements LogicalEntity<PositionModel>, Cloneable {

    private Long id;
    private String world;
    private double x;
    private double y;
    private double z;

    public Position(String world, double x, double y, double z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static Position fromLocation(@NonNull Location location) {
        if (location.getWorld() == null) {
            throw new IllegalArgumentException("Location world cannot be null");
        }
        return new Position(null, location.getWorld().getName(), location.getX(), location.getY(), location.getZ());
    }

    public Location toLocation() {
        return new Location(Bukkit.getWorld(world), x, y, z);
    }

    @Override
    public PositionModel toDataModel() {
        return new PositionModel(id, world, x, y, z);
    }

    public String toRepresentation() {
        return String.format("(%s, %s, %s)", x, y, z);
    }

    public dev.hugog.minesphere.sdk.core.entities.domain.Position toSdkPosition() {
        return new dev.hugog.minesphere.sdk.core.entities.domain.Position(world, (int) x, (int) y, (int) z);
    }

    @Override
    public Position clone() throws CloneNotSupportedException {
        return (Position) super.clone();
    }

}
