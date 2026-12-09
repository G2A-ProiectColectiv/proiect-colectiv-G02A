package ro.rentalplatform.route.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.rentalplatform.route.domain.RouteCache;
import ro.rentalplatform.route.domain.RouteCacheId;
import ro.rentalplatform.route.domain.TravelMode;

import java.util.Optional;

public interface RouteCacheRepository extends JpaRepository<RouteCache, RouteCacheId> {

    Optional<RouteCache> findByListingIdAndPlaceIdAndMode(Long listingId, Long placeId, TravelMode mode);
}
