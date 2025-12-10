package io.github.hugo1307.landguard.utils;

import io.github.hugo1307.landguard.data.domain.Land;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WorldUtil {

    /**
     * Finds a safe teleport location for a player in the given land.
     *
     * @param land the land to find a safe teleport location in
     * @return an Optional containing the safe teleport location if found, otherwise an empty Optional
     */
    public static Optional<Location> findSafeTeleportLocation(Land land) {
        return findNearestSafeLocation(land.getCenter().toLocation(), (int) land.getMinPosition().getY(), (int) land.getMaxPosition().getY(), 0);
    }

    /**
     * Finds a safe teleport location for a player near the location.
     *
     * @param location the location to search around
     * @return an Optional containing the safe teleport location if found, otherwise an empty Optional
     */
    public static Optional<Location> findNearestSafeLocation(Location location) {
        return findNearestSafeLocation(location, -64, 320, 0);
    }

    private static Optional<Location> findNearestSafeLocation(Location center, int minY, int maxY, int iteration) {
        Location safeLocation = null;
        double distanceToLocation = Double.MAX_VALUE;
        for (int y = minY; y <= maxY; y++) {
            Location check = new Location(center.getWorld(), center.getBlockX(), y, center.getBlockZ());
            if (isSafe(check) && distanceToLocation > check.distanceSquared(center)) {
                safeLocation = check.add(0.5, 0, 0.5); // center of block
            }
        }

        if (safeLocation != null) {
            return Optional.of(safeLocation);
        } else if (iteration < 10) {
            // Try to find a safe location in another close location
            if (iteration % 4 == 0) {
                return findNearestSafeLocation(center.clone().add(-iteration, 0, -iteration), minY, maxY, iteration + 1);
            } else if (iteration % 4 == 1) {
                return findNearestSafeLocation(center.clone().add(iteration, 0, iteration), minY, maxY, iteration + 1);
            } else if (iteration % 4 == 2) {
                return findNearestSafeLocation(center.clone().add(-iteration, 0, iteration), minY, maxY, iteration + 1);
            } else {
                return findNearestSafeLocation(center.clone().add(iteration, 0, -iteration), minY, maxY, iteration + 1);
            }
        } else {
            // No safe location found
            return Optional.empty();
        }
    }

    private static boolean isSafe(Location loc) {
        Block ground = loc.getBlock().getRelative(BlockFace.DOWN);
        Block head = loc.getBlock();
        Block aboveHead = loc.getBlock().getRelative(BlockFace.UP);

        // Check 2 blocks of air and solid ground
        if (!ground.getType().isSolid()) return false;
        if (!head.getType().isAir() || !aboveHead.getType().isAir()) return false;

        // Check that surrounding blocks are not too hard to break
        Material[] dangerBlocks = {Material.BEDROCK, Material.OBSIDIAN, Material.BARRIER};
        for (BlockFace face : BlockFace.values()) {
            Block neighbor = head.getRelative(face);
            for (Material mat : dangerBlocks) {
                if (neighbor.getType() == mat) return false;
            }
        }

        return true;
    }

    public static void teleportPlayerBack(Player player, Location previousLocation) {
        Vector directionIgnoringY = new Vector(previousLocation.getDirection().getX(), 0, previousLocation.getDirection().getZ());
        directionIgnoringY.multiply(2);
        previousLocation.subtract(directionIgnoringY);
        player.teleport(previousLocation);
    }

}
