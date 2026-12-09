package ro.rentalplatform.route.service;

import ro.rentalplatform.route.domain.TravelMode;

/** Mapează modul de deplasare din aplicație pe profilul furnizorului de rutare. */
public interface TravelModeMapper {

    String toProviderProfile(TravelMode mode);
}
