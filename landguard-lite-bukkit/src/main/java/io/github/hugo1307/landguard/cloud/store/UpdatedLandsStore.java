package io.github.hugo1307.landguard.cloud.store;

import com.google.inject.Singleton;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Singleton
public class UpdatedLandsStore {

    private final Map<Long, Long> updatedLandsTimestamp;

    public UpdatedLandsStore() {
        this.updatedLandsTimestamp = new HashMap<>();
    }

    public void put(Long landId) {
        updatedLandsTimestamp.put(landId, System.currentTimeMillis());
    }

    public void putInstant(Long landId) {
        updatedLandsTimestamp.put(landId, 0L);
    }

    public Set<Long> popOlderThan(long time, TimeUnit timeUnit) {
        Set<Long> olderLands = updatedLandsTimestamp.entrySet().stream()
                .filter(entry -> entry.getValue() + timeUnit.toMillis(time) < System.currentTimeMillis())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        olderLands.forEach(updatedLandsTimestamp::remove);
        return olderLands;
    }

}
