package io.github.hugo1307.landguard.services.confirmation;

import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * Represents a confirmable operation.
 */
@Getter
@Accessors(fluent = true)
public class ConfirmOperation {

    private final ConfirmOperationType type;
    private final long timestamp;
    private final Object[] data;

    public ConfirmOperation(ConfirmOperationType type, long timestamp, Object... data) {
        this.type = type;
        this.timestamp = timestamp;
        this.data = data;
    }

    /**
     * Get the data at the specified index.
     *
     * @param index    the index of the data
     * @param dataType the type of the data
     * @param <T>      the type of the data
     * @return the data at the specified index
     */
    public <T> T getData(int index, Class<T> dataType) {
        if (index >= data.length || index < 0) {
            return null;
        }
        Object dataAtIndex = data[index];
        if (dataType.isInstance(dataAtIndex)) {
            return dataType.cast(dataAtIndex);
        }
        return null;
    }

    public enum ConfirmOperationType {
        LAND_CREATE,
        LAND_DELETE,
    }
}
