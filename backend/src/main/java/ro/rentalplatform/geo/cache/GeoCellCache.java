package ro.rentalplatform.geo.cache;

import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.util.List;
import java.util.Optional;

/** Cache persistent pe celulă geografică și categorie pentru candidații de facilități (GEOD-04). */
public interface GeoCellCache {

    Optional<List<PlaceCandidate>> get(GeoCellKey cellKey, PlaceCategory category);

    void put(GeoCellKey cellKey, PlaceCategory category, List<PlaceCandidate> candidates);
}
