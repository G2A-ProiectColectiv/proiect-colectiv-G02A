package ro.rentalplatform.geo.provider;

import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.util.List;
import java.util.Set;

/** Contract pentru obținerea facilităților din jurul unui punct geografic (GEOD-01). */
public interface PlacesProvider {

    List<PlaceCandidate> findPlaces(GeoPoint center, int radiusMeters, Set<PlaceCategory> categories);
}
