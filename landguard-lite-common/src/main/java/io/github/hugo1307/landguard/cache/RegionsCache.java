package io.github.hugo1307.landguard.cache;

import com.google.common.cache.*;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.models.LandModel;
import io.github.hugo1307.landguard.repositories.LandRepository;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;

@Singleton
public class RegionsCache implements Cache<Long, Optional<Land>> {

    private final LoadingCache<Long, Optional<Land>> cache;

    @Inject
    public RegionsCache(LandRepository landRepository) {
        this.cache = CacheBuilder.newBuilder()
                .build(new CacheLoader<>() {
                    @Override
                    @NonNull
                    public Optional<Land> load(@NonNull Long key) {
                        return landRepository.findLandById(key).join().map(LandModel::toLogicalEntity);
                    }
                });
    }

    public Optional<Land> get(@NonNull Long key) {
        try {
            return cache.get(key);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Land> getIfPresent(@NonNull Object key) {
        return cache.getIfPresent(key);
    }

    @NotNull
    @Override
    public Optional<Land> get(@NonNull Long key, @NotNull Callable<? extends Optional<Land>> loader) throws ExecutionException {
        return cache.get(key, loader);
    }

    @NotNull
    @Override
    public ImmutableMap<Long, Optional<Land>> getAllPresent(@NonNull Iterable<?> keys) {
        return cache.getAllPresent(keys);
    }

    @Override
    public void put(@NonNull Long key, @NotNull Optional<Land> value) {
        cache.put(key, value);
    }

    @Override
    public void putAll(@NotNull Map<? extends Long, ? extends Optional<Land>> m) {
        cache.putAll(m);
    }

    @Override
    public void invalidate(@NonNull Object key) {
        cache.invalidate(key);
    }

    @Override
    public void invalidateAll(@NonNull Iterable<?> keys) {
        cache.invalidateAll(keys);
    }

    @Override
    public void invalidateAll() {
        cache.invalidateAll();
    }

    @Override
    public long size() {
        return cache.size();
    }

    @Override
    @NonNull
    public CacheStats stats() {
        return cache.stats();
    }

    @NotNull
    @Override
    public ConcurrentMap<Long, Optional<Land>> asMap() {
        return cache.asMap();
    }

    @Override
    public void cleanUp() {
        cache.cleanUp();
    }

}

