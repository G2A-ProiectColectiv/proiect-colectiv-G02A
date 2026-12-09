package ro.rentalplatform.route.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.config.GeoProperties;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Limită de cereri pe minut per IP pentru endpoint-ul public de trasee (NF-25). */
@Component
public class RouteIpRateLimiter {

    private static final int MAX_TRACKED_IPS = 10_000;

    private final GeoProperties geoProperties;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RouteIpRateLimiter(GeoProperties geoProperties) {
        this.geoProperties = geoProperties;
    }

    public boolean tryAcquire(String clientIp) {
        String key = (clientIp == null || clientIp.isBlank()) ? "unknown" : clientIp.trim();
        if (buckets.size() > MAX_TRACKED_IPS && !buckets.containsKey(key)) {
            buckets.clear();
        }
        Bucket bucket = buckets.computeIfAbsent(key, ignored -> createBucket());
        return bucket.tryConsume(1);
    }

    private Bucket createBucket() {
        int limit = Math.max(1, geoProperties.getRoute().getRateLimitPerMinute());
        Bandwidth bandwidth = Bandwidth.builder()
                .capacity(limit)
                .refillGreedy(limit, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(bandwidth).build();
    }
}
