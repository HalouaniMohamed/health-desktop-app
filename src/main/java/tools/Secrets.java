package tools;

/**
 * Reads secrets from environment variables, so that they stay out of Git.
 */
public final class Secrets {

    private Secrets() {
    }

    public static String get(String name) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Missing environment variable: " + name);
        }
        return value;
    }
}
