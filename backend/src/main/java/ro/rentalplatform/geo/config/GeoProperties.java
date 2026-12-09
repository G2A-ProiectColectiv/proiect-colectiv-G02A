package ro.rentalplatform.geo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Configurația furnizorilor geografici, a cotelor și a cache-ului de celule (GEOD-03, GEOD-06). */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.geo")
public class GeoProperties {

    private OverpassProperties overpass = new OverpassProperties();
    private OrsProperties ors = new OrsProperties();
    private CacheProperties cache = new CacheProperties();
    private RefreshProperties refresh = new RefreshProperties();
    private RouteProperties route = new RouteProperties();

    @Getter
    @Setter
    public static class OverpassProperties {
        private String baseUrl = "https://overpass.openstreetmap.fr/api/interpreter";
        private Duration connectTimeout = Duration.ofSeconds(5);
        private Duration readTimeout = Duration.ofSeconds(20);
        private int maxRetries = 2;
        private Duration retryBackoff = Duration.ofMillis(500);
        private int perMinuteLimit = 6;
        private int dailyLimit = 90;
    }

    @Getter
    @Setter
    public static class OrsProperties {
        private String baseUrl = "https://api.heigit.org/openrouteservice";
        private String apiKey = "";
        private Duration connectTimeout = Duration.ofSeconds(5);
        private Duration readTimeout = Duration.ofSeconds(15);
        private int maxRetries = 2;
        private Duration retryBackoff = Duration.ofMillis(500);
        private int matrixPerMinuteLimit = 30;
        private int matrixDailyLimit = 450;
        private int directionsPerMinuteLimit = 30;
        private int directionsDailyLimit = 1800;
    }

    @Getter
    @Setter
    public static class CacheProperties {
        private int cellTtlDays = 30;
        private double cellStepDegrees = 0.01;
    }

    @Getter
    @Setter
    public static class RefreshProperties {
        private int staleDays = 30;
        private int batchSize = 20;
        private Duration retryCooldown = Duration.ofMinutes(15);
    }

    @Getter
    @Setter
    public static class RouteProperties {
        private int rateLimitPerMinute = 30;
    }
}
