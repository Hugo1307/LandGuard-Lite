package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.repositories.AccessGroupRepository;

import java.util.concurrent.CompletableFuture;


public class AccessGroupDataService implements DataService {

    private final AccessGroupRepository accessGroupRepository;

    @Inject
    public AccessGroupDataService(AccessGroupRepository accessGroupRepository) {
        this.accessGroupRepository = accessGroupRepository;
    }

    /**
     * Update an access group in the database.
     *
     * @param accessGroup the access group to update
     * @return a {@link CompletableFuture} that completes when the access group is updated
     */
    public CompletableFuture<Void> update(AccessGroup accessGroup) {
        return accessGroupRepository.update(accessGroup.toDataModel());
    }

}
