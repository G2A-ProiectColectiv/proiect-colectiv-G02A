package ro.rentalplatform.chat.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.policy.MessageRateLimiter;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 30 de mesaje pe minut pe utilizator (CHAT-15), în memoria aplicației. */
@Component
public class Bucket4jMessageRateLimiter implements MessageRateLimiter {

    static final int MESSAGES_PER_MINUTE = 30;

    private final Map<Long, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public boolean tryAcquire(Long userId) {
        return buckets.computeIfAbsent(userId, id -> newBucket()).tryConsume(1);
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(MESSAGES_PER_MINUTE)
                .refillGreedy(MESSAGES_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}
