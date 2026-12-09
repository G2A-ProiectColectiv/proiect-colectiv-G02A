package ro.rentalplatform.geo.cache;

import ro.rentalplatform.geo.provider.model.GeoPoint;

/**
 * Cheie de celulă geografică (~1 km la pas de 0.01 grade) pentru reutilizarea datelor între anunțuri apropiate (GEOD-04).
 */
public record GeoCellKey(int latCell, int lonCell, double stepDegrees) {

    public GeoCellKey {
        if (Double.isNaN(stepDegrees) || stepDegrees <= 0.0) {
            throw new IllegalArgumentException("Pasul celulei trebuie să fie pozitiv.");
        }
    }

    public static GeoCellKey of(GeoPoint point, double stepDegrees) {
        return of(point.latitude(), point.longitude(), stepDegrees);
    }

    public static GeoCellKey of(double latitude, double longitude, double stepDegrees) {
        GeoPoint validated = new GeoPoint(latitude, longitude);
        int latCell = (int) Math.floor(validated.latitude() / stepDegrees);
        int lonCell = (int) Math.floor(validated.longitude() / stepDegrees);
        return new GeoCellKey(latCell, lonCell, stepDegrees);
    }

    public String value() {
        return latCell + ":" + lonCell;
    }

    public GeoPoint center() {
        double rawLat = (latCell + 0.5) * stepDegrees;
        double rawLon = (lonCell + 0.5) * stepDegrees;
        double clampedLat = Math.max(-90.0, Math.min(90.0, rawLat));
        double clampedLon = Math.max(-180.0, Math.min(180.0, rawLon));
        return new GeoPoint(clampedLat, clampedLon);
    }
}
