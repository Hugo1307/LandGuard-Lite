package io.github.hugo1307.landguard.databases;

import io.github.hugo1307.landguard.config.ConfigHandler;
import org.hibernate.cfg.Configuration;

import java.util.Properties;

public class PostgresConfiguration implements DatabaseConfiguration {

    @Override
    public Configuration getConfiguration(ConfigHandler configHandler) {

        Configuration configuration = new Configuration();
        Properties dbConnectionProperties = new Properties();
        io.github.hugo1307.landguard.config.data.DatabaseConfiguration databaseConfiguration = configHandler.getConfiguration().getDatabase();

        String dbName = databaseConfiguration.getName();
        String dbAddress = databaseConfiguration.getAddress();
        int dbPort = databaseConfiguration.getPort();
        String dbUser = databaseConfiguration.getUser();
        String dbPassword = databaseConfiguration.getPassword();

        dbConnectionProperties.put("hibernate.connection.url", String.format("jdbc:postgresql://%s:%d/%s", dbAddress, dbPort, dbName));
        dbConnectionProperties.put("hibernate.connection.username", dbUser);
        dbConnectionProperties.put("hibernate.connection.password", dbPassword);
        dbConnectionProperties.put("hibernate.connection.driver_class", "org.postgresql.Driver");
        dbConnectionProperties.putAll(getCommonProperties());

        configuration.setProperties(dbConnectionProperties);

        return configuration;

    }

}
