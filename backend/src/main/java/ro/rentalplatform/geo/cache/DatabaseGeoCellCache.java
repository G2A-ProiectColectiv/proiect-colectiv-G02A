package ro.rentalplatform.geo.cache;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementare JDBC a cache-ului de celule peste tabela {@code geo_cell_cache} (GEOD-04).
 */
@Service
public class DatabaseGeoCellCache implements GeoCellCache {

    private static final String SELECT_SQL = """
            SELECT payload::text AS payload_text, fetched_at
            FROM geo_cell_cache
            WHERE cell_key = ? AND category = ?
            """;

    private static final String UPSERT_SQL = """
            INSERT INTO geo_cell_cache (cell_key, category, payload, fetched_at)
            VALUES (?, ?, CAST(? AS jsonb), ?)
            ON CONFLICT (cell_key, category) DO UPDATE
            SET payload = EXCLUDED.payload, fetched_at = EXCLUDED.fetched_at
            """;

    private final JdbcTemplate jdbcTemplate;
    private final GeoProperties geoProperties;
    private final Clock clock;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public DatabaseGeoCellCache(JdbcTemplate jdbcTemplate, GeoProperties geoProperties, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.geoProperties = geoProperties;
        this.clock = clock;
    }

    @Override
    public Optional<List<PlaceCandidate>> get(GeoCellKey cellKey, PlaceCategory category) {
        CachedEntry entry = jdbcTemplate.query(
                SELECT_SQL,
                rs -> rs.next()
                        ? new CachedEntry(rs.getString("payload_text"), rs.getTimestamp("fetched_at").toInstant())
                        : null,
                cellKey.value(),
                category.name()
        );
        if (entry == null) {
            return Optional.empty();
        }

        Instant cutoff = clock.instant().minus(Duration.ofDays(geoProperties.getCache().getCellTtlDays()));
        if (entry.fetchedAt().isBefore(cutoff)) {
            return Optional.empty();
        }

        try {
            List<PlaceCandidate> candidates = mapper.readValue(
                    entry.payloadJson(),
                    new TypeReference<List<PlaceCandidate>>() { }
            );
            return Optional.of(candidates);
        } catch (JacksonException ex) {
            return Optional.empty();
        }
    }

    @Override
    public void put(GeoCellKey cellKey, PlaceCategory category, List<PlaceCandidate> candidates) {
        List<PlaceCandidate> safeCandidates = candidates != null ? candidates : List.of();
        String payloadJson;
        try {
            payloadJson = mapper.writeValueAsString(safeCandidates);
        } catch (JacksonException ex) {
            throw new IllegalStateException("Nu am putut serializa candidații pentru cache-ul geografic.", ex);
        }

        jdbcTemplate.update(
                UPSERT_SQL,
                cellKey.value(),
                category.name(),
                payloadJson,
                Timestamp.from(clock.instant())
        );
    }

    private record CachedEntry(String payloadJson, Instant fetchedAt) {
    }
}
