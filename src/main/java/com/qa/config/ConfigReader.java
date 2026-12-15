package com.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Reads settings in this order, first non-blank value wins:
 * 1. JVM system property      -DuserA.password=...
 * 2. environment variable     key upper-cased, dots to underscores: userA.password -> USERA_PASSWORD
 * 3. config.properties        on the classpath (git-ignored; optional when everything comes from 1 or 2, e.g. in Jenkins)
 */
public final class ConfigReader {

    private static final Properties PROPS = load();

    private ConfigReader() {
    }

    public static String get(String key) {
        String value = find(key);
        if (value == null) {
            throw new IllegalStateException("Missing setting '" + key + "': set the environment variable "
                + envName(key) + ", pass -D" + key + "=..., or add it to src/test/resources/config.properties");
        }
        return value;
    }

    public static String get(String key, String defaultValue) {
        String value = find(key);
        return value == null ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = find(key);
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Setting '" + key + "' must be a whole number, got '" + value + "'", e);
        }
    }

    /** userA.password -> USERA_PASSWORD */
    static String envName(String key) {
        return key.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static String find(String key) {
        for (String value : new String[] {System.getProperty(key), System.getenv(envName(key)), PROPS.getProperty(key)}) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }
}
