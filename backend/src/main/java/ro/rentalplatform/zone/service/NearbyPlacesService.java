package ro.rentalplatform.zone.service;

import ro.rentalplatform.zone.dto.NearbyPlaceDto;
import ro.rentalplatform.zone.dto.NearbyPlacesDto;

import java.util.Optional;

/** Citește din baza de date facilitățile deja calculate pentru anunțuri active (ZONA-07). */
public interface NearbyPlacesService {

    NearbyPlacesDto getNearbyPlaces(Long listingId);

    Optional<NearbyPlaceDto> findPlaceForListing(Long listingId, Long placeId);
}
