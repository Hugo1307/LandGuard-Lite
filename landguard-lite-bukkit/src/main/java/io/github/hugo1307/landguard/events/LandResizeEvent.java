package io.github.hugo1307.landguard.events;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Position;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Event called when a land is resized.
 */
@Getter
@RequiredArgsConstructor
public class LandResizeEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private final Land land;
    private final Position oldMinimumPosition;
    private final Position oldMaximumPosition;
    private final Position newMinimumPosition;
    private final Position newMaximumPosition;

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
