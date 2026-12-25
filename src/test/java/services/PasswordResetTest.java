package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAmount;
import org.junit.jupiter.api.Test;

class PasswordResetTest {

    /** A clock that moves only when the test says so. */
    private static class TestClock extends Clock {

        private Instant now = Instant.parse("2026-01-01T10:00:00Z");

        void advance(TemporalAmount time) {
            now = now.plus(time);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    private final TestClock clock = new TestClock();
    private final PasswordReset reset = new PasswordReset("a@example.com", clock);

    @Test
    void theRightCodeWorks() {
        assertFalse(reset.isVerified());
        assertEquals(6, reset.getCode().length());
        assertTrue(reset.verify(" " + reset.getCode() + " "));
        assertTrue(reset.isVerified());
    }

    @Test
    void textInsteadOfNumbersIsOnlyAWrongCode() {
        assertFalse(reset.verify("hello"));
    }

    @Test
    void theCodeDiesAfterTenMinutes() {
        clock.advance(Duration.ofMinutes(10));
        assertFalse(reset.verify(reset.getCode()));
    }

    @Test
    void theCodeDiesAfterFiveWrongTries() {
        for (int i = 0; i < PasswordReset.MAX_TRIES; i++) {
            assertFalse(reset.verify("wrong"));
        }
        assertFalse(reset.verify(reset.getCode()));
    }
}
