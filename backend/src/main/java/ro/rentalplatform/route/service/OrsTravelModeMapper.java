package ro.rentalplatform.route.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.route.domain.TravelMode;

/** Maparea modurilor de deplasare pe profilurile OpenRouteService (TRASEU-05). */
@Component
public class OrsTravelModeMapper implements TravelModeMapper {

    @Override
    public String toProviderProfile(TravelMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Modul de deplasare este obligatoriu.");
        }
        return switch (mode) {
            case FOOT -> "foot-walking";
            case BICYCLE -> "cycling-regular";
            case CAR -> "driving-car";
        };
    }
}
