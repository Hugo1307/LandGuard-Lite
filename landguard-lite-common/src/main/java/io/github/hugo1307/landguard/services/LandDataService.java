package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.cache.RegionsCache;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.models.LandModel;
import io.github.hugo1307.landguard.repositories.LandRepository;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service responsible for managing lands data and performing basic land operations.
 */
@Singleton
public class LandDataService implements DataService {

    private final LandRepository landRepository;
    private final RegionsCache regionsCache;

    @Inject
    public LandDataService(LandRepository landRepository, RegionsCache regionsCache) {
        this.landRepository = landRepository;
        this.regionsCache = regionsCache;
    }

    /**
     * Load all lands from the database to the local cache.
     */
    public void loadAllLands() {
        CompletableFuture.runAsync(() -> landRepository.findAll().thenAccept(landModels ->
                landModels.forEach(landModel -> {
                    Optional<Land> land = Optional.of(landModel.toLogicalEntity());
                    regionsCache.put(landModel.getId(), land);
                })
        ));
    }

    /**
     * Store all lands from the cache to the database.
     */
    public void storeAllLands() {
        CompletableFuture.allOf(
                regionsCache.asMap().values().stream()
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(Land::toDataModel)
                        .map(landRepository::update)
                        .toArray(CompletableFuture[]::new)
        ).join();
    }

    /**
     * Get a land by its id.
     *
     * @param landId the id of the land to get
     * @return an {@link Optional} containing the land if it exists, or an empty optional otherwise
     */
    public Optional<Land> getLandById(long landId) {
        return regionsCache.get(landId);
    }

    /**
     * Get a land by its name.
     *
     * @param landName the name of the land to get
     * @return an {@link Optional} containing the land if it exists, or an empty optional otherwise
     */
    public Optional<Land> getLandByName(String landName) {
        return regionsCache.asMap().values().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(land -> land.getName().equalsIgnoreCase(landName))
                .findFirst();
    }

    /**
     * Get all lands stored in the cache.
     *
     * @return a map of all lands stored in the cache
     */
    public Map<Long, Optional<Land>> getLands() {
        return regionsCache.asMap();
    }

    /**
     * Get all lands owned by the specified player.
     *
     * @param playerId the id of the player to get the lands of
     * @return a set of lands owned by the player
     */
    public Set<Land> getPlayerLands(UUID playerId) {
        return regionsCache.asMap().values().stream()
                .filter(land -> land.isPresent() && land.get().getOwnerId().equals(playerId))
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    /**
     * Check if the specified land intersects with any other land.
     *
     * @param land the land to check for intersections
     * @return true if the land intersects with any other land, false otherwise
     */
    public boolean intersectsExistingLand(Land land) {
        return regionsCache.asMap().values().stream()
                .filter(landInCache -> landInCache.isPresent() && !landInCache.get().getId().equals(land.getId()))
                .anyMatch(existingLand -> existingLand.get().intersects(land));
    }

    /**
     * Save a new land to the database.
     *
     * @param land the land to save
     * @return a {@link CompletableFuture} that will complete with the id of the saved land, or -1 if the save failed
     */
    public CompletableFuture<Long> saveLand(Land land) {
        return landRepository.save(land.toDataModel())
                .thenApply(landModel -> {
                    if (landModel == null) {
                        return -1L;
                    }
                    Land createdLand = landModel.toLogicalEntity();
                    regionsCache.put(landModel.getId(), Optional.of(createdLand));
                    return createdLand.getId();
                });
    }

    /**
     * Update the specified land in the database.
     *
     * <p>This method also updates the cache and ensures it has the same data as the database.
     *
     * @param land the land to update
     * @return a {@link CompletableFuture} that will complete when the update is done
     */
    public CompletableFuture<Void> updateLand(Land land) {
        return landRepository.update(land.toDataModel())
                .thenCompose(v -> landRepository.findLandById(land.getId()))
                .thenAccept(landModel -> regionsCache.put(land.getId(), Optional.of(landModel.orElseThrow().toLogicalEntity())));
    }

    /**
     * Delete the specified land from the database.
     *
     * @param landId the id of the land to delete
     * @return a {@link CompletableFuture} that will complete when the deletion is done
     */
    public CompletableFuture<Void> deleteLand(long landId) {
        return landRepository.deleteById(landId, LandModel.class)
                .thenRun(() -> regionsCache.invalidate(landId));
    }

}
