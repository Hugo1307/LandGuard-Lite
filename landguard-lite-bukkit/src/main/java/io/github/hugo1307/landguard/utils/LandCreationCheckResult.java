package io.github.hugo1307.landguard.utils;

import io.github.hugo1307.landguard.messages.Message;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Represents the result of a land creation check, i.e., the check performed before creating a land to determine
 * whether the creation can proceed or not.
 */
@RequiredArgsConstructor
@Getter
public enum LandCreationCheckResult {
    SUCCESS(Message.LAND_CREATION_CONFIRMED),
    INTERSECTS_EXISTING_LAND(Message.LAND_CREATION_INTERSECTS_EXISTING_LAND),
    MISSING_POSITIONS(Message.LAND_CREATION_TWO_POSITIONS_REQUIRED),
    AREA_EXCEEDS_LIMIT(Message.LAND_CREATION_AREA_EXCEEDS_LIMITS),
    AREA_BELOW_LIMIT(Message.LAND_CREATION_AREA_BELOW_LIMITS),
    MAX_LANDS_REACHED(Message.LAND_CREATION_MAX_LANDS_REACHED),
    CREATION_NOT_STARTED(Message.LAND_CREATION_NOT_STARTED);

    private final Message message;
}
