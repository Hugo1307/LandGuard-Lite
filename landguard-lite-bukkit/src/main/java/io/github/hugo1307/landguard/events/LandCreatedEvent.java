package io.github.hugo1307.landguard.events;

import io.github.hugo1307.landguard.data.domain.Land;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Event called when a land is created.
 *
 * <p>
 * This event occurs after the land is created. Therefore, it is not cancellable.
 */
@Getter
@RequiredArgsConstructor
public class LandCreatedEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Land createdLand;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    @NonNull
    public HandlerList getHandlers() {
        return handlers;
    }

}
