package ro.rentalplatform.route.dto;

import ro.rentalplatform.route.domain.TravelMode;

/** Traseul calculat între un anunț și o facilitate, aliniat cu contractul frontend (TRASEU-03). */
public record RouteDto(
        TravelMode mode,
        int distanceM,
        int durationS,
        String geometry
) {
}
