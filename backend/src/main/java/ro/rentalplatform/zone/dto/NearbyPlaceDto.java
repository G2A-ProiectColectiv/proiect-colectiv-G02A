package ro.rentalplatform.zone.dto;

/** Reprezentarea unei facilități din apropiere, aliniată cu contractul frontend. */
public record NearbyPlaceDto(
        Long id,
        String name,
        String type,
        double latitude,
        double longitude,
        int walkM,
        int walkS
) {
}
