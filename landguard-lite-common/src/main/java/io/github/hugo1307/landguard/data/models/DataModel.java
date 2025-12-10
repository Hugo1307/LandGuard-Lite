package io.github.hugo1307.landguard.data.models;

import io.github.hugo1307.landguard.data.domain.LogicalEntity;

public interface DataModel<T, C extends LogicalEntity<?>> {

    /**
     * Get the id of the entity
     *
     * @return the id of the entity.
     */
    T getId();

    /**
     * Convert data entity to logical entity
     *
     * <p>
     * Converts a data entity to a logical entity - which is used by the logic of the plugin.
     * These logic entities allow the necessary decoupling between the database data and the plugin's logic.
     *
     * @return the logical entity.
     */
    C toLogicalEntity();

}
