package com.ouchi.packaging.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        AppConfig.DbSettings settings = AppConfig.getInstance().getDbSettings();
        Properties properties = new Properties();
        if (!settings.isIntegratedSecurity()) {
            if (settings.getUsername() != null && !settings.getUsername().isBlank()) {
                properties.setProperty("user", settings.getUsername());
            }
            if (settings.getPassword() != null && !settings.getPassword().isBlank()) {
                properties.setProperty("password", settings.getPassword());
            }
        }
        return DriverManager.getConnection(settings.getJdbcUrl(), properties);
    }
}
