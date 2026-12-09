package ro.rentalplatform.zone.service;

import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;

import java.util.List;

/** Strategie de selecție a candidaților dintr-o categorie înaintea calculului matricei pe jos (ZONA-03). */
public interface CandidateSelector {

    List<ScoredCandidate> select(GeoPoint origin, List<PlaceCandidate> candidates, int maxRadiusMeters, int maxCount);

    record ScoredCandidate(PlaceCandidate candidate, int straightMeters) {
    }
}
