package ro.rentalplatform.geo.provider.model;

/** Rezultatul calculului de traseu între două puncte pentru un mod de deplasare. */
public record RouteResult(
        int distanceMeters,
        int durationSeconds,
        String encodedPolyline
) {
}
