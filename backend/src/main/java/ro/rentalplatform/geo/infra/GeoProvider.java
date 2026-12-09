package ro.rentalplatform.geo.infra;

/** Identificatorii furnizorilor externi folosiți pentru urmărirea cotei în baza de date. */
public enum GeoProvider {
    OVERPASS("overpass"),
    ORS_MATRIX("ors-matrix"),
    ORS_DIRECTIONS("ors-directions");

    private final String key;

    GeoProvider(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
