package io.github.hugo1307.landguard.databases;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DatabaseManagementSystem {
    MYSQL(new MySqlConfiguration()),
    MARIADB(new MariaDbConfiguration()),
    POSTGRES(new PostgresConfiguration()),
    SQLITE(new SqlLiteConfiguration());

    private final DatabaseConfiguration databaseConfiguration;

    public static DatabaseManagementSystem fromString(String dbms) {
        for (DatabaseManagementSystem databaseManagementSystem : values()) {
            if (databaseManagementSystem.name().equalsIgnoreCase(dbms)) {
                return databaseManagementSystem;
            }
        }
        return null;
    }

}
