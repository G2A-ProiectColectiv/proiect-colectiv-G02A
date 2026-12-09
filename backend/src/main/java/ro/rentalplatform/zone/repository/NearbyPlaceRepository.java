package ro.rentalplatform.zone.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.rentalplatform.zone.domain.NearbyPlace;

import java.util.List;
import java.util.Optional;

public interface NearbyPlaceRepository extends JpaRepository<NearbyPlace, Long> {

    List<NearbyPlace> findByListingIdOrderByCategoryAscWalkMAscWalkSAscIdAsc(Long listingId);

    Optional<NearbyPlace> findByIdAndListingId(Long id, Long listingId);

    void deleteByListingId(Long listingId);
}
