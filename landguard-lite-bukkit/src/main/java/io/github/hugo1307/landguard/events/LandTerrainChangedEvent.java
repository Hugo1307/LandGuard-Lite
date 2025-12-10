package io.github.hugo1307.landguard.events;

import io.github.hugo1307.landguard.data.domain.Land;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Event called when something in the terrain of a land is changed, e.g. adding or removing blocks.
 */
@Getter
@RequiredArgsConstructor
public class LandTerrainChangedEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private final Land updatedLand;
    private final TerrainUpdateType updateType;
    @Setter
    private boolean cancelled;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    @NonNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public enum TerrainUpdateType {
        BLOCK_ADDED,
        BLOCK_REMOVED
    }

}
