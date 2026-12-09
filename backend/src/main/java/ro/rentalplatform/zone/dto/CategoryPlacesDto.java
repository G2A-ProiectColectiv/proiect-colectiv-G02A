package ro.rentalplatform.zone.dto;

import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.util.List;

/** Cele mai apropiate facilități dintr-o categorie și raza folosită la căutare (ZONA-02, ZONA-04). */
public record CategoryPlacesDto(
        PlaceCategory category,
        int radiusM,
        List<NearbyPlaceDto> places
) {
}
