package io.github.hugo1307.landguard.data.types;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@RequiredArgsConstructor
@Getter
public enum Flag {
    BLOCK_BREAK(Material.DIAMOND_PICKAXE),
    BLOCK_PLACE(Material.GRASS_BLOCK),
    INTERACT(Material.OAK_BUTTON),
    DAMAGE_FRIENDLY_MOBS(Material.WHITE_WOOL),
    DAMAGE_HOSTILE_MOBS(Material.ZOMBIE_HEAD),
    RECEIVE_DAMAGE(Material.SHIELD),
    MOB_SPAWNING(Material.SPAWNER),
    TNT_EXPLOSIONS(Material.TNT),
    CREEPER_EXPLOSIONS(Material.CREEPER_HEAD),
    OTHER_EXPLOSIONS(Material.GUNPOWDER),
    ENTER(Material.OAK_DOOR),
    IGNITE(Material.FLINT_AND_STEEL),
    FIRE_SPREADING(Material.CAMPFIRE),
    BLOCK_SPREADING(Material.MYCELIUM),
    WATER_FLOW(Material.WATER_BUCKET),
    LAVA_FLOW(Material.LAVA_BUCKET),
    PVP(Material.DIAMOND_CHESTPLATE),
    CHEST_ACCESS(Material.CHEST),
    PISTON_USE(Material.PISTON),
    LEAVE_DECAY(Material.OAK_LEAVES),
    RIDE(Material.SADDLE),
    VEHICLE_PLACE(Material.MINECART),
    VEHICLE_DESTROY(Material.TNT_MINECART),
    VEHICLE_USE(Material.CHEST_MINECART),
    BED_USE(Material.RED_BED),
    ITEM_PICKUP(Material.DIAMOND),
    FERTILIZE(Material.BONE_MEAL);

    private final Material representation;

    public static Flag fromString(String flagString) {
        for (Flag flag : Flag.values()) {
            if (flag.name().equalsIgnoreCase(flagString)) {
                return flag;
            }
        }
        return null;
    }
}
