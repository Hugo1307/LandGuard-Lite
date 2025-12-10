package io.github.hugo1307.landguard.containers;

import com.google.inject.Singleton;

import java.util.UUID;

@Singleton
public class MessagingCooldownContainer extends AbstractContainer<UUID, Long> {
    public MessagingCooldownContainer() {
        super( 1000 * 5L);
    }
}
