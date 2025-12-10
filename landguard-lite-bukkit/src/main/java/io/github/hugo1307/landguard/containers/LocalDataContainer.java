package io.github.hugo1307.landguard.containers;

/**
 * Represents a local data object. This kind of object is used for short-lived data that is not meant to be stored in the
 * database.
 */
public interface LocalDataContainer<K, V> {

    /**
     * Store a value in the container.
     *
     * @param key The key to store the value under
     * @param value The value to store
     */
    void store(K key, V value);

    /**
     * Remove a value from the container.
     *
     * @param key The key to remove the value from
     */
    void remove(K key);

    /**
     * Get a value from the container.
     *
     * @param key The key to get the value from
     * @return The value stored under the key
     */
    V get(K key);

    /**
     * Check if the container has a value stored under a key.
     *
     * @param key The key to check
     * @return Whether the container has a value stored under the key
     */
    boolean has(K key);

    /**
     * Collect garbage from the container.
     *
     * <p>
     * This method should be called to remove expired data.
     */
    void collectGarbage();

}
