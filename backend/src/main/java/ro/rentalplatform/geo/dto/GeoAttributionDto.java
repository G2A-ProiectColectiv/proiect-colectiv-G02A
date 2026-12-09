package ro.rentalplatform.geo.dto;

/** Textele de atribuire cerute de furnizorii de date geografice (GEOD-07, ZONA-08). */
public record GeoAttributionDto(
        String source,
        String routingSource,
        String disclaimer
) {

    public static GeoAttributionDto defaults() {
        return new GeoAttributionDto(
                "© OpenStreetMap contributors",
                "Rute: OpenRouteService",
                "Datele despre facilități depind de cât de complet este mapată zona în OpenStreetMap."
        );
    }
}
