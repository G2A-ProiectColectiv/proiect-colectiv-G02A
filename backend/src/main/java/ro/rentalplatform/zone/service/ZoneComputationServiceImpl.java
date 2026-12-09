package ro.rentalplatform.zone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import ro.rentalplatform.common.geo.DistanceCalculator;
import ro.rentalplatform.geo.cache.GeoCellCache;
import ro.rentalplatform.geo.cache.GeoCellKey;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.geo.config.PlaceCategoryRegistry;
import ro.rentalplatform.geo.infra.ProviderUnavailableException;
import ro.rentalplatform.geo.provider.PlacesProvider;
import ro.rentalplatform.geo.provider.RoutingProvider;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.MatrixEntry;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;
import ro.rentalplatform.listing.dto.ListingZoneInfo;
import ro.rentalplatform.listing.service.ListingZoneService;
import ro.rentalplatform.zone.domain.NearbyPlace;
import ro.rentalplatform.zone.repository.NearbyPlaceRepository;
import ro.rentalplatform.zone.service.CandidateSelector.ScoredCandidate;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Calculează în doi pași (linie dreaptă → o singură matrice pe jos) cele mai apropiate 3 facilități
 * per categorie pentru un anunț activ (ZONA-02, ZONA-03, GEOD-04, GEOD-05).
 */
@Service
public class ZoneComputationServiceImpl implements ZoneComputationService {

    private static final Logger log = LoggerFactory.getLogger(ZoneComputationServiceImpl.class);
    private static final int MAX_PLACES_PER_CATEGORY = 3;
    private static final int MAX_MATRIX_DESTINATIONS = 49;

    private final ListingZoneService listingZoneService;
    private final NearbyPlaceRepository nearbyPlaceRepository;
    private final GeoCellCache geoCellCache;
    private final PlacesProvider placesProvider;
    private final RoutingProvider routingProvider;
    private final CandidateSelector candidateSelector;
    private final PlaceCategoryRegistry categoryRegistry;
    private final GeoProperties geoProperties;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public ZoneComputationServiceImpl(
            ListingZoneService listingZoneService,
            NearbyPlaceRepository nearbyPlaceRepository,
            GeoCellCache geoCellCache,
            PlacesProvider placesProvider,
            RoutingProvider routingProvider,
            CandidateSelector candidateSelector,
            PlaceCategoryRegistry categoryRegistry,
            GeoProperties geoProperties,
            TransactionTemplate transactionTemplate,
            Clock clock
    ) {
        this.listingZoneService = listingZoneService;
        this.nearbyPlaceRepository = nearbyPlaceRepository;
        this.geoCellCache = geoCellCache;
        this.placesProvider = placesProvider;
        this.routingProvider = routingProvider;
        this.candidateSelector = candidateSelector;
        this.categoryRegistry = categoryRegistry;
        this.geoProperties = geoProperties;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    @Override
    public void compute(Long listingId) {
        if (listingId == null) {
            return;
        }
        Optional<ListingZoneInfo> infoOpt = listingZoneService.findZoneInfo(listingId);
        if (infoOpt.isEmpty() || !infoOpt.get().active()) {
            return;
        }
        ListingZoneInfo info = infoOpt.get();

        try {
            GeoPoint origin = new GeoPoint(info.latitude(), info.longitude());
            Map<PlaceCategory, List<PlaceCandidate>> candidatesByCategory = loadCandidatesForOrigin(origin);
            List<ScoredCandidate> selected = selectCandidates(origin, candidatesByCategory);
            Instant now = clock.instant();
            List<NearbyPlace> placesToSave = computeTopNearbyPlaces(listingId, origin, selected, now);

            transactionTemplate.executeWithoutResult(status -> {
                nearbyPlaceRepository.deleteByListingId(listingId);
                nearbyPlaceRepository.flush();
                if (!placesToSave.isEmpty()) {
                    nearbyPlaceRepository.saveAll(placesToSave);
                }
                listingZoneService.markZoneComputed(listingId, now);
            });
        } catch (ProviderUnavailableException ex) {
            log.warn(
                    "Calculul zonei pentru anunțul {} a fost amânat; furnizorul {} este indisponibil: {}",
                    listingId,
                    ex.getProvider(),
                    ex.getMessage()
            );
            listingZoneService.markZoneAttemptFailed(listingId, clock.instant());
        }
    }

    private Map<PlaceCategory, List<PlaceCandidate>> loadCandidatesForOrigin(GeoPoint origin) {
        double stepDegrees = geoProperties.getCache().getCellStepDegrees();
        GeoCellKey cellKey = GeoCellKey.of(origin, stepDegrees);

        Map<PlaceCategory, List<PlaceCandidate>> result = new EnumMap<>(PlaceCategory.class);
        Set<PlaceCategory> missingCategories = EnumSet.noneOf(PlaceCategory.class);
        int maxMissingRadius = 0;

        for (PlaceCategoryRegistry.CategoryDefinition definition : categoryRegistry.getAllDefinitions()) {
            PlaceCategory category = definition.category();
            Optional<List<PlaceCandidate>> cached = geoCellCache.get(cellKey, category);
            if (cached.isPresent()) {
                result.put(category, cached.get());
            } else {
                missingCategories.add(category);
                if (definition.radiusM() > maxMissingRadius) {
                    maxMissingRadius = definition.radiusM();
                }
            }
        }

        if (!missingCategories.isEmpty()) {
            GeoPoint cellCenter = cellKey.center();
            double cellMarginMeters = DistanceCalculator.distanceMeters(
                    cellCenter.latitude(),
                    cellCenter.longitude(),
                    Math.min(90.0, cellCenter.latitude() + stepDegrees / 2.0),
                    Math.min(180.0, cellCenter.longitude() + stepDegrees / 2.0)
            );
            int queryRadius = maxMissingRadius + (int) Math.ceil(cellMarginMeters);
            List<PlaceCandidate> fetched = placesProvider.findPlaces(cellCenter, queryRadius, missingCategories);

            Map<PlaceCategory, List<PlaceCandidate>> grouped = new EnumMap<>(PlaceCategory.class);
            for (PlaceCategory category : missingCategories) {
                grouped.put(category, new ArrayList<>());
            }
            for (PlaceCandidate candidate : fetched) {
                List<PlaceCandidate> bucket = grouped.get(candidate.category());
                if (bucket != null) {
                    bucket.add(candidate);
                }
            }
            for (PlaceCategory category : missingCategories) {
                List<PlaceCandidate> list = List.copyOf(grouped.get(category));
                geoCellCache.put(cellKey, category, list);
                result.put(category, list);
            }
        }

        return result;
    }

    private List<ScoredCandidate> selectCandidates(
            GeoPoint origin,
            Map<PlaceCategory, List<PlaceCandidate>> candidatesByCategory
    ) {
        List<ScoredCandidate> selected = new ArrayList<>();
        for (PlaceCategoryRegistry.CategoryDefinition definition : categoryRegistry.getAllDefinitions()) {
            List<PlaceCandidate> candidates = candidatesByCategory.getOrDefault(definition.category(), List.of());
            List<ScoredCandidate> categorySelected = candidateSelector.select(
                    origin,
                    candidates,
                    definition.radiusM(),
                    definition.maxCandidates()
            );
            selected.addAll(categorySelected);
        }
        if (selected.size() > MAX_MATRIX_DESTINATIONS) {
            return List.copyOf(selected.subList(0, MAX_MATRIX_DESTINATIONS));
        }
        return List.copyOf(selected);
    }

    private List<NearbyPlace> computeTopNearbyPlaces(
            Long listingId,
            GeoPoint origin,
            List<ScoredCandidate> selected,
            Instant computedAt
    ) {
        if (selected.isEmpty()) {
            return List.of();
        }

        List<GeoPoint> destinations = selected.stream()
                .map(scored -> new GeoPoint(scored.candidate().latitude(), scored.candidate().longitude()))
                .toList();

        List<MatrixEntry> matrix = routingProvider.walkingMatrix(origin, destinations);
        Map<PlaceCategory, List<RoutedCandidate>> byCategory = new EnumMap<>(PlaceCategory.class);

        for (MatrixEntry entry : matrix) {
            if (!entry.isReachable()) {
                continue;
            }
            int idx = entry.destinationIndex();
            if (idx < 0 || idx >= selected.size()) {
                continue;
            }
            ScoredCandidate scored = selected.get(idx);
            byCategory.computeIfAbsent(scored.candidate().category(), k -> new ArrayList<>())
                    .add(new RoutedCandidate(scored, entry.distanceMeters(), entry.durationSeconds()));
        }

        List<NearbyPlace> results = new ArrayList<>();
        Comparator<RoutedCandidate> comparator = Comparator.comparingInt(RoutedCandidate::walkM)
                .thenComparingInt(RoutedCandidate::walkS)
                .thenComparingInt(rc -> rc.scored().straightMeters());

        for (PlaceCategoryRegistry.CategoryDefinition definition : categoryRegistry.getAllDefinitions()) {
            List<RoutedCandidate> routed = byCategory.get(definition.category());
            if (routed == null || routed.isEmpty()) {
                continue;
            }
            routed.stream()
                    .sorted(comparator)
                    .limit(MAX_PLACES_PER_CATEGORY)
                    .map(rc -> toEntity(listingId, rc, computedAt))
                    .forEach(results::add);
        }

        return results;
    }

    private NearbyPlace toEntity(Long listingId, RoutedCandidate routed, Instant computedAt) {
        PlaceCandidate candidate = routed.scored().candidate();
        return NearbyPlace.builder()
                .listingId(listingId)
                .category(candidate.category())
                .subtypeLabel(candidate.subtypeLabel())
                .name(candidate.name())
                .osmId(candidate.osmId())
                .latitude(candidate.latitude())
                .longitude(candidate.longitude())
                .straightM(routed.scored().straightMeters())
                .walkM(routed.walkM())
                .walkS(routed.walkS())
                .computedAt(computedAt)
                .build();
    }

    private record RoutedCandidate(ScoredCandidate scored, int walkM, int walkS) {
    }
}
