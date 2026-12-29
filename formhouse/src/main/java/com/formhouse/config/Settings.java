package com.formhouse.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

public final class Settings {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Settings.class.getResourceAsStream("/formhouse.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read formhouse.properties", e);
        }
    }

    private Settings() {}

    public static String schoolName() {
        return PROPS.getProperty("school.name", "Basic School").trim();
    }

    public static String academicYear() {
        return PROPS.getProperty("academic.year", "2026/2027").trim();
    }

    public static int currentTerm() {
        try {
            return Integer.parseInt(PROPS.getProperty("current.term", "1").trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /**
     * Shared network file when db.path is set; otherwise a private file under the user home.
     * Put the same path on every office PC so they share one register.
     */
    public static Path databasePath() {
        String configured = PROPS.getProperty("db.path", "").trim();
        if (!configured.isEmpty()) {
            return Path.of(configured);
        }
        return Path.of(System.getProperty("user.home"), ".formhouse", "school.db");
    }
}
