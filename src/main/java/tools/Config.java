package tools;

/**
 * Reads the configuration from environment variables, so that no password is
 * written in the code. A Java system property with the same name wins: the
 * tests use this to point the application to their own database.
 */
public final class Config {

    private Config() {
    }

    public static String get(String name, String defaultValue) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static String require(String name) {
        String value = get(name, null);
        if (value == null) {
            throw new IllegalStateException("Missing environment variable: " + name);
        }
        return value;
    }

    public static boolean isSet(String... names) {
        for (String name : names) {
            if (get(name, null) == null) {
                return false;
            }
        }
        return true;
    }
}
