package io.github.hugo1307.landguard.data;

import io.github.hugo1307.landguard.data.models.DataModel;
import org.hibernate.Session;

import java.util.function.Consumer;

public interface DataHandler {

    /**
     * Access a Hibernate session
     *
     * <p>
     * This method should be used to access a Hibernate SessionFactory. It will also close the SessionFactory when it
     * is no longer needed.
     *
     * @param consumer The consumer that will use the SessionFactory
     */
    void useSession(Consumer<Session> consumer);

    /**
     * Register an entity to be used by Hibernate
     *
     * @param entity The entity to register
     */
    void registerEntity(Class<? extends DataModel<?,?>> entity);

}
