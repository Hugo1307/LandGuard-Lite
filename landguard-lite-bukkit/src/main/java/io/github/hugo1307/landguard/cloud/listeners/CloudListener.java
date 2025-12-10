package io.github.hugo1307.landguard.cloud.listeners;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import dev.hugog.minesphere.sdk.core.MineSphereSDK;
import io.github.hugo1307.landguard.cloud.store.UpdatedLandsStore;
import io.github.hugo1307.landguard.events.*;
import io.github.hugo1307.landguard.services.LandService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.logging.Logger;

@Singleton
public class CloudListener implements Listener {

    private final Logger logger;
    private final MineSphereSDK mineSphereSDK;
    private final UpdatedLandsStore updatedLandsStore;
    private final LandService landService;

    @Inject
    public CloudListener(@Named("pluginLogger") Logger logger, MineSphereSDK mineSphereSDK, UpdatedLandsStore updatedLandsStore,
                         LandService landService) {
        this.logger = logger;
        this.mineSphereSDK = mineSphereSDK;
        this.updatedLandsStore = updatedLandsStore;
        this.landService = landService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandCreated(LandCreatedEvent event) {
        mineSphereSDK.buildServer().createTerrain(event.getCreatedLand().toTerrain())
                .executeAsync().thenAccept(terrain -> {
                    event.getCreatedLand().setCloudId(terrain.getId());
                    landService.updateLand(event.getCreatedLand());
                    // Schedule the terrain blocks update after creation
                    updatedLandsStore.putInstant(event.getCreatedLand().getId());
                })
                .exceptionally(ex -> {
                    logger.warning("Unable to create land in the MineSphere Cloud. Cause: " + ex.getMessage());
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandDelete(LandDeleteEvent event) {
        mineSphereSDK.buildServer().deleteTerrain((int) event.getLandId())
                .executeAsync()
                .exceptionally(ex -> {
                    logger.warning("Unable to delete land in the MineSphere Cloud. Cause: " + ex.getMessage());
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandDescriptionUpdate(LandDescriptionUpdateEvent event) {
        mineSphereSDK.buildServer().updateTerrainDescription(event.getLand().getId().intValue(), event.getNewDescription())
                .executeAsync()
                .exceptionally(ex -> {
                    logger.warning("Unable to update land description in the MineSphere Cloud. Cause: " + ex.getMessage());
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandRename(LandRenameEvent event) {
        mineSphereSDK.buildServer().renameTerrain(event.getLand().getId().intValue(), event.getNewName())
                .executeAsync()
                .exceptionally(ex -> {
                    logger.warning("Unable to rename land in the MineSphere Cloud. Cause: " + ex.getMessage());
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandResize(LandResizeEvent event) {
        mineSphereSDK.buildServer().resizeTerrain(
                        event.getLand().getId().intValue(),
                        event.getNewMinimumPosition().toSdkPosition(),
                        event.getNewMaximumPosition().toSdkPosition()
                ).executeAsync()
                .exceptionally(ex -> {
                    logger.warning("Unable to resize land in the MineSphere Cloud. Cause: " + ex.getMessage());
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLandTerrainChanged(LandTerrainChangedEvent event) {
        updatedLandsStore.put(event.getUpdatedLand().getId());
    }

}

