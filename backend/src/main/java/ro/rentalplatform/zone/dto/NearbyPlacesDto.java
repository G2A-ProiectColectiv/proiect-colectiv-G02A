package ro.rentalplatform.zone.dto;

import ro.rentalplatform.geo.dto.GeoAttributionDto;

import java.time.Instant;
import java.util.List;

/** Răspunsul pentru secțiunea „În apropiere” a unui anunț activ (ZONA-01, ZONA-06, ZONA-08). */
public record NearbyPlacesDto(
        NearbyStatus status,
        Instant computedAt,
        Instant lastAttemptAt,
        List<CategoryPlacesDto> categories,
        GeoAttributionDto attribution
) {
}
