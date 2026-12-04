package ro.rentalplatform.chat;

import org.junit.jupiter.api.Test;
import ro.rentalplatform.chat.service.Bucket4jMessageRateLimiter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Bucket4jMessageRateLimiterTest {

    @Test
    void thirtyFirstMessageInAMinuteIsRefused() {
        Bucket4jMessageRateLimiter limiter = new Bucket4jMessageRateLimiter();

        for (int i = 0; i < 30; i++) {
            assertTrue(limiter.tryAcquire(1L), "mesajul " + (i + 1) + " trebuie acceptat");
        }
        assertFalse(limiter.tryAcquire(1L));
    }

    @Test
    void limitIsPerUser() {
        Bucket4jMessageRateLimiter limiter = new Bucket4jMessageRateLimiter();
        for (int i = 0; i < 30; i++) {
            limiter.tryAcquire(1L);
        }

        assertTrue(limiter.tryAcquire(2L));
    }
}
