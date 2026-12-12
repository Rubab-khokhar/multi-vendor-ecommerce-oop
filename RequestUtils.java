package com.learn.ecommerce.servlet;

/**
 * Small helper methods shared by the servlets.
 */
public final class RequestUtils {

    private RequestUtils() {
    }

    /**
     * Converts a request parameter (always a String) to an int.
     * If it is missing or not a number, returns defaultValue instead of crashing.
     */
    public static int parseInt(String value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Returns the trimmed text, or "" if it is null. */
    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
