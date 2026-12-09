package ro.rentalplatform.geo.infra;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ro.rentalplatform.geo.config.GeoProperties;

import java.sql.Date;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;

/**
 * Impune limita pe minut (în memorie) și limita zilnică persistentă în PostgreSQL (GEOD-03).
 */
@Service
public class DatabaseApiQuotaService implements ApiQuotaService {

    private static final String ACQUIRE_DAILY_SQL = """
            INSERT INTO external_api_usage (provider, day, count)
            VALUES (?, ?, 1)
            ON CONFLICT (provider, day) DO UPDATE
            SET count = external_api_usage.count + 1
            WHERE external_api_usage.count < ?
            """;

    private static final String SELECT_DAILY_SQL = """
            SELECT count
            FROM external_api_usage
            WHERE provider = ? AND day = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final GeoProperties geoProperties;
    private final Clock clock;
    private final Map<GeoProvider, Object> locks = new EnumMap<>(GeoProvider.class);
    private final Map<GeoProvider, Deque<Instant>> minuteWindows = new EnumMap<>(GeoProvider.class);

    public DatabaseApiQuotaService(JdbcTemplate jdbcTemplate, GeoProperties geoProperties, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.geoProperties = geoProperties;
        this.clock = clock;
        for (GeoProvider provider : GeoProvider.values()) {
            locks.put(provider, new Object());
            minuteWindows.put(provider, new ArrayDeque<>());
        }
    }

    @Override
    public boolean tryAcquire(GeoProvider provider) {
        int perMinuteLimit = getPerMinuteLimit(provider);
        int dailyLimit = getDailyLimit(provider);
        if (perMinuteLimit <= 0 || dailyLimit <= 0) {
            return false;
        }

        synchronized (locks.get(provider)) {
            Instant now = clock.instant();
            Deque<Instant> window = minuteWindows.get(provider);
            Instant cutoff = now.minusSeconds(60);
            while (!window.isEmpty() && !window.peekFirst().isAfter(cutoff)) {
                window.pollFirst();
            }
            if (window.size() >= perMinuteLimit) {
                return false;
            }

            LocalDate todayUtc = LocalDate.ofInstant(now, ZoneOffset.UTC);
            int updated = jdbcTemplate.update(
                    ACQUIRE_DAILY_SQL,
                    provider.key(),
                    Date.valueOf(todayUtc),
                    dailyLimit
            );
            if (updated == 0) {
                return false;
            }
            window.addLast(now);
            return true;
        }
    }

    @Override
    public int getDailyCount(GeoProvider provider) {
        LocalDate todayUtc = LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
        Integer count = jdbcTemplate.query(
                SELECT_DAILY_SQL,
                rs -> rs.next() ? rs.getInt(1) : 0,
                provider.key(),
                Date.valueOf(todayUtc)
        );
        return count != null ? count : 0;
    }

    private int getPerMinuteLimit(GeoProvider provider) {
        return switch (provider) {
            case OVERPASS -> geoProperties.getOverpass().getPerMinuteLimit();
            case ORS_MATRIX -> geoProperties.getOrs().getMatrixPerMinuteLimit();
            case ORS_DIRECTIONS -> geoProperties.getOrs().getDirectionsPerMinuteLimit();
        };
    }

    private int getDailyLimit(GeoProvider provider) {
        return switch (provider) {
            case OVERPASS -> geoProperties.getOverpass().getDailyLimit();
            case ORS_MATRIX -> geoProperties.getOrs().getMatrixDailyLimit();
            case ORS_DIRECTIONS -> geoProperties.getOrs().getDirectionsDailyLimit();
        };
    }
}
