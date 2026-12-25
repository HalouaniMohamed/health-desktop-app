package services;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Protects the passwords with bcrypt.
 * <p>
 * The first version encrypted them with AES. Encryption can be undone by anyone
 * who has the key. A hash cannot be undone: we hash what the user types, and we
 * compare. Each hash has its own random salt, so two users with the same
 * password have different hashes.
 *
 * @author rayen
 */
public final class PasswordHasher {

    private static final int COST = 12;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public static boolean matches(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
