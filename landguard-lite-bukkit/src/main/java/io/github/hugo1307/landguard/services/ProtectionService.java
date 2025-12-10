package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Position;
import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.data.types.Flag;
import org.bukkit.Location;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ProtectionService implements DomainService {

    private final LandService landService;
    private final ProtectionFlagDataService protectionFlagDataService;

    @Inject
    public ProtectionService(LandService landService, ProtectionFlagDataService protectionFlagDataService) {
        this.landService = landService;
        this.protectionFlagDataService = protectionFlagDataService;
    }

    /**
     * Get the protected land in a specific location.
     *
     * @param location the location to check
     * @return an {@link Optional} containing the land if found, empty otherwise
     */
    public Optional<Land> getProtectedLand(Location location) {
        Position position = Position.fromLocation(location);

        return landService.getAllLands().stream()
                .filter(land -> land.contains(position))
                .findFirst();
    }

    /**
     * Check if a flag is enabled in a land.
     *
     * @param land the land to check
     * @param flag the flag to check
     * @return true if the flag is enabled, false otherwise
     */
    public boolean isFlagEnabled(Land land, Flag flag) {
        return land.getFlags().stream()
                .anyMatch(protectionFlag -> protectionFlag.getFlag() == flag && protectionFlag.isEnabled());
    }

    /**
     * Set the flag of a land to a specific value.
     *
     * @param land    the land to set the flag
     * @param flag    the flag to set
     * @param enabled the value to set the flag
     */
    public void setFlag(Land land, Flag flag, boolean enabled) {
        Optional<ProtectionFlag> optionalProtectionFlag = land.getFlags().stream()
                .filter(protectionFlag -> protectionFlag.getFlag() == flag)
                .findFirst();

        if (optionalProtectionFlag.isEmpty()) {
            throw new IllegalArgumentException("Flag not found in land");
        }

        ProtectionFlag protectionFlag = optionalProtectionFlag.get();
        protectionFlag.setEnabled(enabled);
    }

    /**
     * Toggle the flag value.
     *
     * <p>
     * If the flag is true, changes to false and if false changes to true. If it doesn't exist, creates as false.
     *
     * @param land the land to set the flag
     * @param flag the flag to toggle
     * @return the updated protection flag
     */
    public ProtectionFlag toggleFlag(Land land, Flag flag) {
        Optional<ProtectionFlag> optionalProtectionFlag = land.getFlags().stream()
                .filter(protectionFlag -> protectionFlag.getFlag() == flag)
                .findFirst();

        return optionalProtectionFlag.map(protectionFlag -> {
            protectionFlag.setEnabled(!protectionFlag.isEnabled());
            return protectionFlag;
        }).orElseThrow(() -> new IllegalArgumentException("Flag not found in land"));

    }

    /**
     * Update the protection flag in the database.
     *
     * @param protectionFlag the protection flag to update
     * @return a {@link CompletableFuture} that completes when the operation is done
     */
    public CompletableFuture<Void> updateProtectionFlag(ProtectionFlag protectionFlag) {
        return protectionFlagDataService.updateProtectionFlag(protectionFlag);
    }

}
