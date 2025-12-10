package io.github.hugo1307.landguard.containers;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractContainer<K, V> implements LocalDataContainer<K, V> {

    private final Map<K, V> entities;
    private final Map<K, Long> expiration;
    private final long expirationTime;

    protected AbstractContainer(long expirationTime) {
        this.entities = new HashMap<>();
        this.expiration = new HashMap<>();
        this.expirationTime = expirationTime;
    }

    @Override
    public void store(K key, V value) {
        entities.put(key, value);
        expiration.put(key, getExpirationTime());
    }

    @Override
    public void remove(K key) {
        entities.remove(key);
        expiration.remove(key);
    }

    @Override
    public V get(K key) {
        collectGarbage();
        return entities.get(key);
    }

    @Override
    public boolean has(K key) {
        collectGarbage();
        return entities.containsKey(key);
    }

    @Override
    public void collectGarbage() {
        Set<K> keysToRemove = expiration.entrySet().stream()
                .filter(entry -> entry.getValue() < System.currentTimeMillis())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        keysToRemove.forEach(this::remove);
    }

    private Long getExpirationTime() {
        return System.currentTimeMillis() + expirationTime;
    }

}
