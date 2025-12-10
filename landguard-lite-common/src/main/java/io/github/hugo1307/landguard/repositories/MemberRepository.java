package io.github.hugo1307.landguard.repositories;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.data.models.MemberModel;

@Singleton
public class MemberRepository extends AbstractRepository<Long, MemberModel> {

    @Inject
    public MemberRepository(DataHandler dataHandler) {
        super(dataHandler);
    }

}
