package io.github.hugo1307.landguard.containers;

import com.google.inject.Singleton;
import io.github.hugo1307.landguard.data.domain.Land;
import java.util.UUID;

@Singleton
public class LandCreationContainer extends AbstractContainer<UUID, Land> {
    public LandCreationContainer() {
        super( 1000 * 60 * 5L);
    }
}