package com.learn.ecommerce.servlet;

import java.io.File;

/**
 * All application settings in ONE place.
 *
 * Why a config class? If the port or database file ever changes, you only
 * edit this file instead of searching through the whole project.
 */
public final class AppConfig {

    /** Port of the web server. Override with:  PORT=9090 mvn compile exec:exec */
    public static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

    /**
     * The folder of this module (learn-ecommerce/).
     * When started with Maven, the working directory is already this folder.
     * When started from an IDE it may be the parent folder, so we check both.
     */
    public static final File BASE_DIR = findBaseDir();

    /** JSP pages, CSS and images live here. */
    public static final File WEBAPP_DIR = findWebappDir();

    /** Compiled .class files (Maven puts them here). */
    public static final File CLASSES_DIR = new File(BASE_DIR, "target/classes");

    /** The SQLite database is just this one file. It is created automatically. */
    public static final File DB_FILE = new File(BASE_DIR, "data/shop.db");

    /**
     * JDBC URL = "jdbc:" + driver name + ":" + where the database is.
     * For SQLite that is simply the path to the file.
     * (For MySQL it would look like  jdbc:mysql://localhost:3306/shop )
     */
    public static final String DB_URL = "jdbc:sqlite:" + DB_FILE.getAbsolutePath();

    private AppConfig() {
        // utility class: no objects needed
    }

    private static File findBaseDir() {
        File here = new File(System.getProperty("user.dir"));
        if (hasWebappLayout(here)) {
            return here;
        }
        File child = new File(here, "learn-ecommerce");
        if (hasWebappLayout(child)) {
            return child;
        }
        throw new IllegalStateException(
                "Cannot find the web application files. Run the app from the project folder.");
    }

    private static File findWebappDir() {
        File conventionalWebapp = new File(BASE_DIR, "src/main/webapp");
        if (conventionalWebapp.isDirectory()) {
            return conventionalWebapp;
        }
        return new File(BASE_DIR, "src/main/resources/database");
    }

    private static boolean hasWebappLayout(File directory) {
        return new File(directory, "src/main/webapp").isDirectory()
                || new File(directory, "src/main/resources/database/WEB-INF").isDirectory();
    }
}
