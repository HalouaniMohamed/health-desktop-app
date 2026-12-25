package services;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * One request to change a forgotten password: a secret code goes to the email of
 * the user. The code has a short life and few tries, because 6 digits are easy to
 * guess with enough tries.
 */
public class PasswordReset {

    static final Duration LIFETIME = Duration.ofMinutes(10);
    static final int MAX_TRIES = 5;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final String email;
    private final String code;
    private final Clock clock;
    private final Instant expiresAt;
    private int tries;
    private boolean verified;

    public PasswordReset(String email) {
        this(email, Clock.systemUTC());
    }

    PasswordReset(String email, Clock clock) {
        this.email = email;
        this.clock = clock;
        this.code = String.format("%06d", RANDOM.nextInt(1_000_000));
        this.expiresAt = clock.instant().plus(LIFETIME);
    }

    public boolean verify(String typedCode) {
        tries++;
        verified = tries <= MAX_TRIES
                && clock.instant().isBefore(expiresAt)
                && code.equals(typedCode.trim());
        return verified;
    }

    public boolean isVerified() {
        return verified;
    }

    public String getEmail() {
        return email;
    }

    public String getCode() {
        return code;
    }
}
