package ro.rentalplatform.zone.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.geo.DistanceCalculator;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;

import java.util.Comparator;
import java.util.List;

/** Alege primii K candidați din rază, ordonați după distanța în linie dreaptă (Haversine). */
@Component
public class StraightLineCandidateSelector implements CandidateSelector {

    @Override
    public List<ScoredCandidate> select(
            GeoPoint origin,
            List<PlaceCandidate> candidates,
            int maxRadiusMeters,
            int maxCount
    ) {
        if (origin == null || candidates == null || candidates.isEmpty() || maxRadiusMeters <= 0 || maxCount <= 0) {
            return List.of();
        }

        return candidates.stream()
                .map(candidate -> new ScoredCandidate(
                        candidate,
                        DistanceCalculator.distanceMetersRounded(
                                origin.latitude(),
                                origin.longitude(),
                                candidate.latitude(),
                                candidate.longitude()
                        )
                ))
                .filter(scored -> scored.straightMeters() <= maxRadiusMeters)
                .sorted(Comparator.comparingInt(ScoredCandidate::straightMeters)
                        .thenComparing(scored -> scored.candidate().osmId()))
                .limit(maxCount)
                .toList();
    }
}
