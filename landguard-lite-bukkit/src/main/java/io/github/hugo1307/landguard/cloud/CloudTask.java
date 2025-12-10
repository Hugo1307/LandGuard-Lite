package io.github.hugo1307.landguard.cloud;

import com.google.inject.Inject;
import dev.hugog.minesphere.sdk.bukkit.WorldManager;
import dev.hugog.minesphere.sdk.core.MineSphereSDK;
import dev.hugog.minesphere.sdk.core.entities.domain.Server;
import dev.hugog.minesphere.sdk.core.entities.domain.blocks.Object3D;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.cloud.store.UpdatedLandsStore;
import io.github.hugo1307.landguard.services.LandService;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class CloudTask implements Runnable {

    private final LandGuardLite plugin;
    private final Server server;
    private final UpdatedLandsStore updatedLandsStore;
    private final LandService landService;

    @Inject
    public CloudTask(LandGuardLite plugin, UpdatedLandsStore updatedLandsStore, MineSphereSDK mineSphereSDK, LandService landService) {
        this.plugin = plugin;
        this.server = mineSphereSDK.buildServer();
        this.updatedLandsStore = updatedLandsStore;
        this.landService = landService;
    }

    @Override
    public void run() {
        updatedLandsStore.popOlderThan(10, TimeUnit.SECONDS).forEach(landId ->
                landService.getLandById(landId).ifPresent(land -> {
                    WorldManager worldManager = new WorldManager(plugin, Bukkit.getWorld(land.getMinPosition().getWorld()));
                    List<Object3D> landBlocks = worldManager.scan(land.getMinPosition().toSdkPosition(), land.getMaxPosition().toSdkPosition());
                    server.updateTerrainBlocks(landId.intValue(), landBlocks).executeAsync();
                })
        );
    }

}
