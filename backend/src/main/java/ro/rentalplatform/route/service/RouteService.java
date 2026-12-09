package ro.rentalplatform.route.service;

import ro.rentalplatform.route.domain.TravelMode;
import ro.rentalplatform.route.dto.RouteDto;

/** Calculează sau returnează din cache traseul de la un anunț activ la o facilitate (TRASEU-04). */
public interface RouteService {

    RouteDto getRoute(Long listingId, Long placeId, TravelMode mode);
}
