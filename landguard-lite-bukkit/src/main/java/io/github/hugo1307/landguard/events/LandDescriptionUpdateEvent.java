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
 * Event called when the description of a land is updated.
 */
@Getter
@RequiredArgsConstructor
public class LandDescriptionUpdateEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private final Land land;
    private final String oldDescription;
    private final String newDescription;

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

}
