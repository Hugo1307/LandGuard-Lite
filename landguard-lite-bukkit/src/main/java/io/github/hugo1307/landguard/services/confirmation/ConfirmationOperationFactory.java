package io.github.hugo1307.landguard.services.confirmation;

import io.github.hugo1307.landguard.data.domain.Land;

/**
 * Factory class for creating confirmation operations.
 */
public final class ConfirmationOperationFactory {

    /**
     * Create a land creation confirmation operation.
     *
     * @return a {@link ConfirmOperation} representing the land creation confirmation
     */
    public static ConfirmOperation createLandCreateConfirmation() {
        return new ConfirmOperation(ConfirmOperation.ConfirmOperationType.LAND_CREATE, System.currentTimeMillis());
    }

    /**
     * Create a land deletion confirmation operation.
     *
     * @param land the land to delete
     * @return a {@link ConfirmOperation} representing the land deletion confirmation
     */
    public static ConfirmOperation createLandDeleteConfirmation(Land land) {
        return new ConfirmOperation(ConfirmOperation.ConfirmOperationType.LAND_DELETE, System.currentTimeMillis(), land);
    }

}
