package ro.rentalplatform.zone.mapper;

import org.springframework.stereotype.Component;
import ro.rentalplatform.zone.domain.NearbyPlace;
import ro.rentalplatform.zone.dto.NearbyPlaceDto;

/** Transformă entitatea {@link NearbyPlace} în {@link NearbyPlaceDto}. */
@Component
public class NearbyPlaceMapper {

    public NearbyPlaceDto toDto(NearbyPlace place) {
        return new NearbyPlaceDto(
                place.getId(),
                place.getName(),
                place.getSubtypeLabel(),
                place.getLatitude(),
                place.getLongitude(),
                place.getWalkM(),
                place.getWalkS()
        );
    }
}
