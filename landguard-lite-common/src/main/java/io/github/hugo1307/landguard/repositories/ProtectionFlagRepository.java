package io.github.hugo1307.landguard.repositories;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.data.models.ProtectionFlagModel;

public class ProtectionFlagRepository extends AbstractRepository<Long, ProtectionFlagModel> {

    @Inject
    public ProtectionFlagRepository(DataHandler dataHandler) {
        super(dataHandler);
    }

}
