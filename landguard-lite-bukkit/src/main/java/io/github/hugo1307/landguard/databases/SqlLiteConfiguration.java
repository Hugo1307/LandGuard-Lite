package io.github.hugo1307.landguard.databases;

import io.github.hugo1307.landguard.config.ConfigHandler;
import org.hibernate.cfg.Configuration;

import java.io.File;
import java.util.Properties;

public class SqlLiteConfiguration implements DatabaseConfiguration {

    @Override
    public Configuration getConfiguration(ConfigHandler configHandler) {

        Configuration configuration = new Configuration();
        Properties dbConnectionProperties = new Properties();
        io.github.hugo1307.landguard.config.data.DatabaseConfiguration databaseConfiguration = configHandler.getConfiguration().getDatabase();

        String dbName = databaseConfiguration.getName();
        String dbUser = databaseConfiguration.getUser();
        String dbPassword = databaseConfiguration.getPassword();
        String databasePath = getDatabasePath(configHandler.getDataFolder(), dbName);

        dbConnectionProperties.putAll(getCommonProperties());
        dbConnectionProperties.put("hibernate.hbm2ddl.auto", "none");
        dbConnectionProperties.put("hibernate.connection.url", String.format("jdbc:sqlite:%s", databasePath));
        dbConnectionProperties.put("hibernate.connection.username", dbUser);
        dbConnectionProperties.put("hibernate.connection.password", dbPassword);
        dbConnectionProperties.put("hibernate.dialect", "org.hibernate.community.dialect.SQLiteDialect");
        dbConnectionProperties.put("hibernate.connection.driver_class", "org.sqlite.JDBC");

        configuration.setProperties(dbConnectionProperties);

        return configuration;

    }

    private String getDatabasePath(File pluginDataFolder, String dbName) {
        File parentDirectory = new File(pluginDataFolder, "database");
        if (!parentDirectory.exists()) {
            if (!parentDirectory.mkdirs()) {
                throw new RuntimeException("Could not create database directory");
            }
        }
        return new File(parentDirectory, dbName).getAbsolutePath();
    }

}
