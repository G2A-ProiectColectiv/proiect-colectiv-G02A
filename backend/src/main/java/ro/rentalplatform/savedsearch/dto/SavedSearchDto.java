package ro.rentalplatform.savedsearch.dto;

import ro.rentalplatform.savedsearch.domain.AlertFrequency;

import java.time.Instant;
import java.util.Map;

/** {@code newMatches}: câte anunțuri noi s-au potrivit de la ultima vizită (CAUT-14). */
public record SavedSearchDto(
        Long id,
        String name,
        Map<String, Object> filters,
        String sort,
        AlertFrequency frequency,
        long newMatches,
        Instant lastSeenAt,
        Instant createdAt
) {
}
