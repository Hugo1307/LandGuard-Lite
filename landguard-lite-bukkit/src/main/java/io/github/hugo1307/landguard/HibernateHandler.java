package io.github.hugo1307.landguard;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.data.models.*;
import io.github.hugo1307.landguard.databases.DatabaseConfiguration;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.logging.Logger;

@Singleton
public class HibernateHandler implements DataHandler {

    private final Logger pluginLogger;
    private final ConfigHandler configHandler;
    private final DatabaseConfiguration databaseConfiguration;
    private final Set<Class<?>> annotatedClasses;

    private SessionFactory sessionFactory;

    @Inject
    public HibernateHandler(@Named("pluginLogger") Logger pluginLogger, ConfigHandler configHandler, DatabaseConfiguration databaseConfiguration) {
        this.pluginLogger = pluginLogger;
        this.configHandler = configHandler;
        this.databaseConfiguration = databaseConfiguration;
        this.annotatedClasses = new HashSet<>(Set.of(
                LandModel.class,
                PositionModel.class,
                MemberModel.class,
                AccessGroupModel.class,
                ProtectionFlagModel.class
        ));
    }

    @Override
    public void useSession(Consumer<Session> consumer) {

        if (sessionFactory == null) {
            sessionFactory = buildSessionFactory();
        }

        try (Session session = sessionFactory.openSession()) {
            consumer.accept(session);
        } catch (HibernateException e) {
            pluginLogger.severe("Error accessing Hibernate session: " + e);
            throw e;
        }

    }

    @Override
    public void registerEntity(Class<? extends DataModel<?,?>> entity) {
        boolean entityAdded = annotatedClasses.add(entity);
        if (entityAdded) {
            sessionFactory.close();
            sessionFactory = buildSessionFactory();
        }
    }

    private SessionFactory buildSessionFactory() {

        try {

            Configuration configuration = databaseConfiguration.getConfiguration(configHandler);
            registerModels(configuration);
            StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties()).build();

            SessionFactory sessionFactory = configuration.buildSessionFactory(serviceRegistry);
            sessionFactory.openSession();

            return sessionFactory;

        } catch (HibernateException e) {
            pluginLogger.severe("Error creating Hibernate SessionFactory: " + e);
            throw e;
        }

    }

    private void registerModels(Configuration configuration) {
        annotatedClasses.forEach(configuration::addAnnotatedClass);
    }


}
