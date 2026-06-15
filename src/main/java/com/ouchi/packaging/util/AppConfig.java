package com.ouchi.packaging.util;

import com.ouchi.packaging.exception.AppException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class AppConfig {
    private static final AppConfig INSTANCE = new AppConfig();
    private final Properties properties = new Properties();
    private final Path configPath = Paths.get("config", "application.properties");

    private AppConfig() {
        load();
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public final void load() {
        properties.clear();
        if (Files.exists(configPath)) {
            try (InputStream inputStream = Files.newInputStream(configPath)) {
                properties.load(inputStream);
            } catch (IOException ex) {
                throw new AppException("Failed to load configuration from " + configPath.toAbsolutePath(), ex);
            }
        }
    }

    public String get(String key, String defaultValue) {
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        String systemProperty = System.getProperty(key);
        if (systemProperty != null && !systemProperty.isBlank()) {
            return systemProperty.trim();
        }
        return properties.getProperty(key, defaultValue).trim();
    }

    public String get(String key) {
        return get(key, "");
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public double getDouble(String key, double defaultValue) {
        String value = get(key, String.valueOf(defaultValue));
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public Path getConfigPath() {
        return configPath.toAbsolutePath();
    }

    public DbSettings getDbSettings() {
        String rawConnectionString = get("DB_SQLSERVER_CONNECTION_STRING");
        if (!rawConnectionString.isBlank()) {
            return fromSqlServerConnectionString(rawConnectionString);
        }

        String jdbcUrl = get("DB_JDBC_URL");
        if (!jdbcUrl.isBlank()) {
            DbSettings settings = new DbSettings();
            settings.setJdbcUrl(jdbcUrl);
            settings.setUsername(get("DB_USER"));
            settings.setPassword(get("DB_PASSWORD"));
            settings.setIntegratedSecurity(getBoolean("DB_INTEGRATED_SECURITY", false));
            return settings;
        }

        DbSettings settings = new DbSettings();
        settings.setServer(get("DB_SERVER", "."));
        settings.setDatabase(get("DB_DATABASE", "JsDb"));
        settings.setUsername(get("DB_USER"));
        settings.setPassword(get("DB_PASSWORD"));
        settings.setIntegratedSecurity(getBoolean("DB_INTEGRATED_SECURITY", false));
        settings.setEncrypt(getBoolean("DB_ENCRYPT", false));
        settings.setTrustServerCertificate(getBoolean("DB_TRUST_SERVER_CERTIFICATE", true));
        settings.setJdbcUrl(buildJdbcUrl(settings));
        return settings;
    }

    private DbSettings fromSqlServerConnectionString(String rawConnectionString) {
        Map<String, String> values = new HashMap<>();
        String[] parts = rawConnectionString.split(";");
        for (String part : parts) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2) {
                values.put(pair[0].trim().toLowerCase(Locale.ROOT), pair[1].trim());
            }
        }

        DbSettings settings = new DbSettings();
        settings.setServer(firstNonBlank(values.get("data source"), values.get("server"), get("DB_SERVER", ".")));
        settings.setDatabase(firstNonBlank(values.get("initial catalog"), values.get("database"), get("DB_DATABASE", "JsDb")));
        settings.setUsername(firstNonBlank(values.get("user id"), values.get("uid"), get("DB_USER")));
        settings.setPassword(firstNonBlank(values.get("password"), values.get("pwd"), get("DB_PASSWORD")));
        settings.setIntegratedSecurity(Boolean.parseBoolean(firstNonBlank(
                values.get("integrated security"),
                String.valueOf(getBoolean("DB_INTEGRATED_SECURITY", false))
        )));
        settings.setEncrypt(Boolean.parseBoolean(firstNonBlank(
                values.get("encrypt"),
                String.valueOf(getBoolean("DB_ENCRYPT", false))
        )));
        settings.setTrustServerCertificate(Boolean.parseBoolean(firstNonBlank(
                values.get("trust server certificate"),
                String.valueOf(getBoolean("DB_TRUST_SERVER_CERTIFICATE", true))
        )));
        settings.setJdbcUrl(buildJdbcUrl(settings));
        return settings;
    }

    private String buildJdbcUrl(DbSettings settings) {
        StringBuilder builder = new StringBuilder("jdbc:sqlserver://");
        builder.append(settings.getServer());
        builder.append(";databaseName=").append(settings.getDatabase());
        builder.append(";encrypt=").append(settings.isEncrypt());
        builder.append(";trustServerCertificate=").append(settings.isTrustServerCertificate());
        if (settings.isIntegratedSecurity()) {
            builder.append(";integratedSecurity=true");
        }
        return builder.toString();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    public static class DbSettings {
        private String server;
        private String database;
        private String jdbcUrl;
        private String username;
        private String password;
        private boolean integratedSecurity;
        private boolean encrypt;
        private boolean trustServerCertificate;

        public String getServer() {
            return server;
        }

        public void setServer(String server) {
            this.server = server;
        }

        public String getDatabase() {
            return database;
        }

        public void setDatabase(String database) {
            this.database = database;
        }

        public String getJdbcUrl() {
            return jdbcUrl;
        }

        public void setJdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public boolean isIntegratedSecurity() {
            return integratedSecurity;
        }

        public void setIntegratedSecurity(boolean integratedSecurity) {
            this.integratedSecurity = integratedSecurity;
        }

        public boolean isEncrypt() {
            return encrypt;
        }

        public void setEncrypt(boolean encrypt) {
            this.encrypt = encrypt;
        }

        public boolean isTrustServerCertificate() {
            return trustServerCertificate;
        }

        public void setTrustServerCertificate(boolean trustServerCertificate) {
            this.trustServerCertificate = trustServerCertificate;
        }
    }
}
