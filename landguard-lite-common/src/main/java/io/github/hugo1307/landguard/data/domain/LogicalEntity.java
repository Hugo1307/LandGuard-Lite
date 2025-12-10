package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.DataModel;

public interface LogicalEntity<T extends DataModel<?, ?>> {

    T toDataModel();

}
