package io.github.hugo1307.landguard.containers;

import com.google.inject.Singleton;
import io.github.hugo1307.landguard.services.confirmation.ConfirmOperation;

import java.util.UUID;

@Singleton
public class ConfirmationContainer extends AbstractContainer<UUID, ConfirmOperation> {
    public ConfirmationContainer() {
        super(1000 * 60 * 5L);
    }
}
