package com.ouchi.packaging.util;

import com.ouchi.packaging.exception.AppException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class ConfigUtil {
    private static final ConfigUtil INSTANCE = new ConfigUtil();
    private final Properties properties = new Properties();
    private final Path configPath = Paths.get("config", "application.properties");
    private String loadedSource = "";

    private ConfigUtil() {
        load();
    }

    public static ConfigUtil getInstance() {
        return INSTANCE;
    }

    public final void load() {
        properties.clear();
        loadedSource = "";

        if (Files.exists(configPath)) {
            try (InputStream inputStream = Files.newInputStream(configPath)) {
                properties.load(inputStream);
                loadedSource = configPath.toAbsolutePath().toString();
                return;
            } catch (IOException ex) {
                throw new AppException("Failed to load configuration from " + configPath.toAbsolutePath(), ex);
            }
        }

        try (InputStream inputStream = ConfigUtil.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
                loadedSource = "classpath:application.properties";
            }
        } catch (IOException ex) {
            throw new AppException("Failed to load configuration from the classpath application.properties file.", ex);
        }
    }

    public Path getConfigPath() {
        return configPath.toAbsolutePath();
    }

    public String getLoadedSource() {
        return loadedSource;
    }

    public String getSmtpHost() {
        return getRequired("smtp.host", "SMTP_HOST");
    }

    public int getSmtpPort() {
        String value = getRequired("smtp.port", "SMTP_PORT");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new AppException("Invalid SMTP port. Update smtp.port or SMTP_PORT with a numeric value.", ex);
        }
    }

    public String getSmtpUsername() {
        return getRequired("smtp.username", "SMTP_USERNAME");
    }

    public String getSmtpPassword() {
        return getRequired("smtp.password", "SMTP_PASSWORD");
    }

    public String getSmtpFrom() {
        return getRequired("smtp.from", "SMTP_FROM");
    }

    public boolean isSmtpTlsEnabled() {
        return Boolean.parseBoolean(getOptional("smtp.tls", "SMTP_TLS", "true"));
    }

    public String getOptional(String propertyKey, String envKey, String defaultValue) {
        String value = firstNonBlank(
                System.getenv(envKey),
                System.getenv(propertyKey),
                System.getProperty(envKey),
                System.getProperty(propertyKey),
                properties.getProperty(propertyKey),
                properties.getProperty(envKey)
        );
        return value == null ? defaultValue : value;
    }

    public String getRequired(String propertyKey, String envKey) {
        String value = getOptional(propertyKey, envKey, "");
        if (!value.isBlank()) {
            return value;
        }

        String locationHint = loadedSource.isBlank()
                ? configPath.toAbsolutePath().toString()
                : loadedSource;
        throw new AppException("Missing required config '" + propertyKey + "'. Add it to " + locationHint
                + " or set environment variable " + envKey + ".");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
