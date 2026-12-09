package ro.rentalplatform.geo.provider.model;

/** Punct geografic exprimat în grade (WGS84). */
public record GeoPoint(double latitude, double longitude) {

    public GeoPoint {
        if (Double.isNaN(latitude) || latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitudinea trebuie să fie între -90 și 90.");
        }
        if (Double.isNaN(longitude) || longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitudinea trebuie să fie între -180 și 180.");
        }
    }
}
