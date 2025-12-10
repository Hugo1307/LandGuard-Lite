package io.github.hugo1307.landguard.repositories;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.data.models.LandModel;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class LandRepository extends AbstractRepository<Long, LandModel> {

    @Inject
    public LandRepository(DataHandler dataHandler) {
        super(dataHandler);
    }

    public CompletableFuture<List<LandModel>> findAll() {
        return fetchListQuery("FROM LandModel", Collections.emptyList(), LandModel.class);
    }

    public CompletableFuture<Optional<LandModel>> findLandById(Long landId) {
        return fetchSingleQuery("FROM LandModel WHERE id=?1", Collections.singletonList(landId), LandModel.class);
    }

}
