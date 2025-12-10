package io.github.hugo1307.landguard.repositories;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.data.models.AccessGroupModel;

public class AccessGroupRepository extends AbstractRepository<Long, AccessGroupModel>{

    @Inject
    public AccessGroupRepository(DataHandler dataHandler) {
        super(dataHandler);
    }

}
