package io.github.hugo1307.landguard.events;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Event called when a land is deleted.
 */
@Getter
@RequiredArgsConstructor
public class LandDeleteEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private final long landId;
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
