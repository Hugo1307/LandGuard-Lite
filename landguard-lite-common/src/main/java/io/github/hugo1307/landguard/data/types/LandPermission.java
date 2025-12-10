package io.github.hugo1307.landguard.data.types;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

import java.util.Optional;

@RequiredArgsConstructor
@Getter
public enum LandPermission {
    BREAK_BLOCKS(Material.DIAMOND_PICKAXE),
    PLACE_BLOCKS(Material.GRASS_BLOCK),
    INTERACT(Material.OAK_BUTTON),
    DAMAGE_FRIENDLY_MOBS(Material.WHITE_WOOL),
    DAMAGE_HOSTILE_MOBS(Material.ZOMBIE_HEAD),
    ENTER(Material.OAK_DOOR),
    IGNITE(Material.FLINT_AND_STEEL),
    CHEST_ACCESS(Material.CHEST),
    RIDE(Material.SADDLE),
    VEHICLE_DESTROY(Material.TNT_MINECART),
    VEHICLE_USE(Material.CHEST_MINECART),
    BED_USE(Material.RED_BED),
    ITEM_PICKUP(Material.DIAMOND),
    FERTILIZE(Material.BONE_MEAL),
    TELEPORT(Material.ENDER_PEARL),
    MANAGE_MEMBERS(Material.PLAYER_HEAD),
    MANAGE_ROLES(Material.PLAYER_HEAD),
    MANAGE_PERMISSIONS(Material.CHEST),
    MANAGE_FLAGS(Material.CHEST),
    EXPAND(Material.DIAMOND_HOE),
    RENAME(Material.NAME_TAG),
    UPDATE_DESCRIPTION(Material.BOOK),
    DELETE(Material.BARRIER),
    RESTORE(Material.CLOCK);

    private final Material representation;

    public static Optional<LandPermission> fromString(String permission) {
        for (LandPermission landPermission : LandPermission.values()) {
            if (landPermission.name().equalsIgnoreCase(permission)) {
                return Optional.of(landPermission);
            }
        }
        return Optional.empty();
    }

}
