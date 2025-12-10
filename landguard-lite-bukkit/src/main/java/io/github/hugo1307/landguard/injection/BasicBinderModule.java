package io.github.hugo1307.landguard.injection;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.name.Names;
import dev.hugog.minesphere.sdk.core.MineSphereSDK;
import dev.hugog.minesphere.sdk.core.MineSphereSDKImpl;
import dev.hugog.minesphere.sdk.core.authentication.ServerAuth;
import io.github.hugo1307.landguard.HibernateHandler;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.data.DataHandler;
import io.github.hugo1307.landguard.databases.DatabaseConfiguration;
import io.github.hugo1307.landguard.databases.DatabaseManagementSystem;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.logging.Logger;

public class BasicBinderModule extends AbstractModule {

    private final LandGuardLite plugin;

    public BasicBinderModule(LandGuardLite plugin) {
        this.plugin = plugin;
    }

    public Injector createInjector() {
        return Guice.createInjector(this);
    }

    @Override
    protected void configure() {

        this.bind(LandGuardLite.class).toInstance(plugin);

        this.bind(Logger.class)
                .annotatedWith(Names.named("pluginLogger"))
                .toInstance(plugin.getLogger());

        this.bind(FileConfiguration.class)
                .annotatedWith(Names.named("pluginConfig"))
                .toInstance(plugin.getConfig());

        ConfigHandler configHandler = new ConfigHandler(plugin);
        this.bind(ConfigHandler.class).toInstance(configHandler);

        this.bind(HibernateHandler.class);
        this.bind(DatabaseConfiguration.class)
                .toInstance(bindDatabaseConfiguration(configHandler));
        this.bind(DataHandler.class)
                .to(HibernateHandler.class);

        this.bind(MineSphereSDK.class).toInstance(MineSphereSDKImpl.builder()
                .withBaseUrl("http://localhost:8080/api")
                .withAuth(obtainMineSphereServerAuth(configHandler))
                .build());

    }

    private DatabaseConfiguration bindDatabaseConfiguration(ConfigHandler configHandler) {
        String databaseType = configHandler.getConfiguration().getDatabase().getDbms();

        DatabaseManagementSystem configuredDbms = DatabaseManagementSystem.fromString(databaseType);
        if (configuredDbms == null) {
            throw new IllegalArgumentException("Invalid database type: " + databaseType);
        }
        return configuredDbms.getDatabaseConfiguration();
    }

    private ServerAuth obtainMineSphereServerAuth(ConfigHandler configHandler) {
        return ServerAuth.builder()
                .serverId(configHandler.getConfiguration().getCloud().getServerId())
                .serverKey(configHandler.getConfiguration().getCloud().getServerSecret())
                .build();
    }

}
