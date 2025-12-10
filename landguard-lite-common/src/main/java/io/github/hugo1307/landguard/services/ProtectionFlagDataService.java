package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.repositories.ProtectionFlagRepository;

import java.util.concurrent.CompletableFuture;

public class ProtectionFlagDataService implements DataService {

    private final ProtectionFlagRepository protectionFlagRepository;

    @Inject
    public ProtectionFlagDataService(ProtectionFlagRepository protectionFlagRepository) {
        this.protectionFlagRepository = protectionFlagRepository;
    }

    /**
     * Update a protection flag in the database.
     *
     * @param protectionFlag the protection flag to update
     * @return a {@link CompletableFuture} that resolves when the protection flag is updated
     */
    public CompletableFuture<Void> updateProtectionFlag(ProtectionFlag protectionFlag) {
        return protectionFlagRepository.update(protectionFlag.toDataModel());
    }

}
