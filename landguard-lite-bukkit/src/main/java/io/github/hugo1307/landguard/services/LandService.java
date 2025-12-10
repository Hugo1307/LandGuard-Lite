package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.Direction;
import io.github.hugo1307.landguard.events.*;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.LandExpansionResult;
import io.github.hugo1307.landguard.utils.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Wrapper to manipulate data related to lands.
 *
 * <p>
 * It wraps the {@link LandDataService} to allow the plugin to perform certain operations when data is being manipulated.
 * Examples of such operations includes triggering events, logging, etc.
 */
public class LandService implements DomainService {

    private final LandGuardLite plugin;
    private final LandDataService landDataService;
    private final LanguageTranslationService translationService;
    private final ConfigHandler configHandler;

    @Inject
    public LandService(LandGuardLite plugin, LandDataService landDataService, LanguageTranslationService translationService, ConfigHandler configHandler) {
        this.plugin = plugin;
        this.landDataService = landDataService;
        this.translationService = translationService;
        this.configHandler = configHandler;
    }

    /**
     * Get all lands.
     *
     * @return a set containing all lands
     */
    public Set<Land> getAllLands() {
        return landDataService.getLands().values().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    /**
     * Get a land by its id.
     *
     * @param landId the id of the land
     * @return an optional containing the land if it exists, empty otherwise
     */
    public Optional<Land> getLandById(long landId) {
        return landDataService.getLandById(landId);
    }

    /**
     * Get a land by its name.
     *
     * @param landName the name of the land
     * @return an optional containing the land if it exists, empty otherwise
     */
    public Optional<Land> getLandByName(String landName) {
        return landDataService.getLandByName(landName);
    }

    /**
     * Get all lands owned by a player.
     *
     * @param playerUniqueId the unique id of the player
     * @return a set of lands owned by the player
     */
    public Set<Land> getPlayerOwnedLands(UUID playerUniqueId) {
        return landDataService.getPlayerLands(playerUniqueId);
    }

    /**
     * Check if a land intersects with an existing land.
     *
     * @param land the land to check
     * @return true if the land intersects with an existing land, false otherwise
     */
    public boolean intersectsExistingLand(Land land) {
        return landDataService.intersectsExistingLand(land);
    }

    /**
     * Check if a land with the specified id exists.
     *
     * @param landId the id of the land to check
     * @return true if the land exists, false otherwise
     */
    public boolean doesLandExist(long landId) {
        return this.getLandById(landId).isPresent();
    }

    /**
     * Save a land to the database.
     *
     * @param land the land to save
     * @return a {@link CompletableFuture} containing the id of the land if the operation was successful, null otherwise
     */
    public CompletableFuture<Long> saveLand(Land land) {
        return landDataService.saveLand(land);
    }

    /**
     * Update the land in the database.
     *
     * @param land the land to update
     * @return a {@link CompletableFuture} that completes when the operation is finished
     */
    public CompletableFuture<Void> updateLand(Land land) {
        return landDataService.updateLand(land);
    }

    /**
     * Remove a land from the database.
     *
     * @param landId the id of the land to remove
     * @return a {@link CompletableFuture} that completes when the operation is finished
     */
    public CompletableFuture<Void> removeLand(long landId) {
        LandDeleteEvent event = new LandDeleteEvent(landId);
        Bukkit.getPluginManager().callEvent(event);

        if (!event.isCancelled()) {
            return landDataService.deleteLand(landId);
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Rename a land.
     *
     * @param land    the land to rename
     * @param newName the new name of the land
     * @return a {@link CompletableFuture} that completes when the operation is finished
     */
    public CompletableFuture<Void> renameLand(Land land, String newName) {
        LandRenameEvent event = new LandRenameEvent(land, land.getName(), newName);
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.getPluginManager().callEvent(event));

        if (!event.isCancelled()) {
            land.setName(newName);
            return updateLand(land);
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Update the description of a land.
     *
     * @param land           the land to update
     * @param newDescription the new description of the land
     * @return a {@link CompletableFuture} that completes when the operation is finished
     */
    public CompletableFuture<Void> updateLandDescription(Land land, String newDescription) {
        LandDescriptionUpdateEvent event = new LandDescriptionUpdateEvent(land, land.getDescription(), newDescription);
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.getPluginManager().callEvent(event));

        if (!event.isCancelled()) {
            land.setDescription(newDescription);
            return updateLand(land);
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Teleport a player to a land.
     *
     * @param player the player to teleport
     * @param land   the land to teleport the player to
     */
    public void teleportPlayerToLand(Player player, Land land) {
        Optional<Location> safeLocation = WorldUtil.findSafeTeleportLocation(land);

        if (safeLocation.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.LAND_TELEPORT_NO_SAFE_LOCATION);
            return;
        }

        AtomicInteger count = new AtomicInteger(3);
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            player.sendTitle(translationService.translate(player, Message.LAND_TELEPORT_WAITING_TITLE),
                    translationService.translate(player, Message.LAND_TELEPORT_WAITING_DESCRIPTION, String.valueOf(count.getAndDecrement())), 10, 20, 10);
            if (count.get() < 0) {
                player.teleport(safeLocation.get());
                player.sendTitle(translationService.translate(player, Message.LAND_TELEPORT_TELEPORTED_TITLE),
                        translationService.translate(player, Message.LAND_TELEPORT_TELEPORTED_DESCRIPTION, land.getName()), 20, 20 * 2, 20);
                task.cancel();
            }
        }, 0, 20);
    }

    /**
     * Create a visual representation of the land using particles.
     *
     * @param land     the land to preview
     * @param duration the duration of the preview (in seconds)
     */
    public void previewLand(Land land, int duration) {
        Location minLocation = land.getMinPosition().toLocation();
        Location maxLocation = land.getMaxPosition().toLocation().add(1, 1, 1);
        World landWorld = minLocation.getWorld();

        if (landWorld == null) {
            return;
        }

        Particle particle = Particle.FLAME;
        double particleSpeed = .005;
        double precision = 0.5;
        long previewStartTime = System.currentTimeMillis();

        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            for (double x = minLocation.getX(); x <= maxLocation.getX(); x += precision) {
                landWorld.spawnParticle(particle, x, minLocation.getY(), minLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, x, maxLocation.getY(), minLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, x, minLocation.getY(), maxLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, x, maxLocation.getY(), maxLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
            }
            for (double y = minLocation.getY(); y <= maxLocation.getY(); y += precision) {
                landWorld.spawnParticle(particle, minLocation.getX(), y, minLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, maxLocation.getX(), y, minLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, minLocation.getX(), y, maxLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, maxLocation.getX(), y, maxLocation.getZ(), 0, 0, 0, 0, particleSpeed, null, true);
            }
            for (double z = minLocation.getZ(); z <= maxLocation.getZ(); z += precision) {
                landWorld.spawnParticle(particle, minLocation.getX(), minLocation.getY(), z, 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, maxLocation.getX(), minLocation.getY(), z, 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, minLocation.getX(), maxLocation.getY(), z, 0, 0, 0, 0, particleSpeed, null, true);
                landWorld.spawnParticle(particle, maxLocation.getX(), maxLocation.getY(), z, 0, 0, 0, 0, particleSpeed, null, true);
            }
            if (System.currentTimeMillis() - previewStartTime >= duration * 1000L) {
                task.cancel();
            }
        }, 0, 10);

    }

    /**
     * Calculate the amount of blocks that would be expanded if the land was expanded in the specified direction by the
     *
     * @param land      the land to calculate the expansion
     * @param direction the direction to expand the land to
     * @param amount    the amount of blocks to expand the land
     * @return the amount of blocks that would be expanded
     */
    public long calculateLandExpansionBlocks(Land land, Direction direction, int amount) {
        Land clonedLand;
        try {
            clonedLand = land.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Failed to clone land");
        }
        expandLandTerrain(clonedLand, direction, amount);
        return (long) (clonedLand.getArea() - land.getArea());

    }

    /**
     * Expand the land in the specified direction by the specified amount.
     *
     * <p>
     * The method performs checks to ensure that the land expansion is valid.
     *
     * @param land      the land to expand
     * @param direction the direction to expand the land to
     * @param amount    the amount of blocks to expand the land
     * @return the result of the land expansion
     */
    public LandExpansionResult expandLand(Land land, Direction direction, int amount) {
        Land clonedLand;

        try {
            clonedLand = land.clone();
        } catch (CloneNotSupportedException e) {
            // FIXME: Add new expansion result for this case
            return LandExpansionResult.CANCELED;
        }

        expandLandTerrain(clonedLand, direction, amount);
        if (landDataService.intersectsExistingLand(clonedLand)) {
            return LandExpansionResult.INTERSECTS_LAND;
        }

        int maxLandSize = configHandler.getConfiguration().getLand().getMaxLandArea();
        if (clonedLand.getArea() > maxLandSize) {
            return LandExpansionResult.EXCEEDS_MAX_SIZE;
        }

        LandResizeEvent landResizeEvent = new LandResizeEvent(land, land.getMinPosition(), land.getMaxPosition(),
                clonedLand.getMinPosition(), clonedLand.getMaxPosition());
        Bukkit.getPluginManager().callEvent(landResizeEvent);

        if (landResizeEvent.isCancelled()) {
            return LandExpansionResult.CANCELED;
        }

        expandLandTerrain(land, direction, amount);
        return LandExpansionResult.SUCCESS;
    }

    /**
     * Expand the land terrain in the specified direction by the specified amount.
     *
     * @param land      the land object to expand
     * @param direction the direction to expand the land to
     * @param amount    the amount of blocks to expand the land
     */
    private void expandLandTerrain(Land land, Direction direction, int amount) {
        switch (direction) {
            case NORTH:
                land.getMinPosition().setZ(land.getMinPosition().getZ() - amount);
                break;
            case SOUTH:
                land.getMaxPosition().setZ(land.getMaxPosition().getZ() + amount);
                break;
            case WEST:
                land.getMinPosition().setX(land.getMinPosition().getX() - amount);
                break;
            case EAST:
                land.getMaxPosition().setX(land.getMaxPosition().getX() + amount);
                break;
            case UP:
                land.getMaxPosition().setY(land.getMaxPosition().getY() + amount);
                break;
            case DOWN:
                land.getMinPosition().setY(land.getMinPosition().getY() - amount);
                break;
        }
    }

}
