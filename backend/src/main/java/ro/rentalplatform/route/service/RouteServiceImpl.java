package ro.rentalplatform.route.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.geo.provider.RoutingProvider;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.RouteResult;
import ro.rentalplatform.listing.dto.ListingZoneInfo;
import ro.rentalplatform.listing.service.ListingZoneService;
import ro.rentalplatform.route.domain.RouteCache;
import ro.rentalplatform.route.domain.TravelMode;
import ro.rentalplatform.route.dto.RouteDto;
import ro.rentalplatform.route.repository.RouteCacheRepository;
import ro.rentalplatform.zone.dto.NearbyPlaceDto;
import ro.rentalplatform.zone.service.NearbyPlacesService;

import java.time.Clock;
import java.util.Optional;

@Service
public class RouteServiceImpl implements RouteService {

    private static final Logger log = LoggerFactory.getLogger(RouteServiceImpl.class);

    private final ListingZoneService listingZoneService;
    private final NearbyPlacesService nearbyPlacesService;
    private final RouteCacheRepository routeCacheRepository;
    private final RoutingProvider routingProvider;
    private final TravelModeMapper travelModeMapper;
    private final Clock clock;

    public RouteServiceImpl(
            ListingZoneService listingZoneService,
            NearbyPlacesService nearbyPlacesService,
            RouteCacheRepository routeCacheRepository,
            RoutingProvider routingProvider,
            TravelModeMapper travelModeMapper,
            Clock clock
    ) {
        this.listingZoneService = listingZoneService;
        this.nearbyPlacesService = nearbyPlacesService;
        this.routeCacheRepository = routeCacheRepository;
        this.routingProvider = routingProvider;
        this.travelModeMapper = travelModeMapper;
        this.clock = clock;
    }

    @Override
    public RouteDto getRoute(Long listingId, Long placeId, TravelMode mode) {
        if (listingId == null || placeId == null || mode == null) {
            throw new BadRequestException("Parametrii traseului sunt obligatorii.");
        }

        ListingZoneInfo listing = listingZoneService.findZoneInfo(listingId)
                .filter(ListingZoneInfo::active)
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));

        NearbyPlaceDto place = nearbyPlacesService.findPlaceForListing(listingId, placeId)
                .orElseThrow(() -> new NotFoundException("Facilitatea nu a fost găsită pentru acest anunț."));

        Optional<RouteCache> cached = routeCacheRepository.findByListingIdAndPlaceIdAndMode(listingId, placeId, mode);
        if (cached.isPresent()) {
            RouteCache entry = cached.get();
            return new RouteDto(entry.getMode(), entry.getDistanceM(), entry.getDurationS(), entry.getGeometry());
        }

        RouteResult computed = routingProvider.route(
                new GeoPoint(listing.latitude(), listing.longitude()),
                new GeoPoint(place.latitude(), place.longitude()),
                travelModeMapper.toProviderProfile(mode)
        );

        saveToCacheSafely(listingId, placeId, mode, computed);

        return new RouteDto(
                mode,
                computed.distanceMeters(),
                computed.durationSeconds(),
                computed.encodedPolyline()
        );
    }

    private void saveToCacheSafely(Long listingId, Long placeId, TravelMode mode, RouteResult computed) {
        RouteCache entity = RouteCache.builder()
                .listingId(listingId)
                .placeId(placeId)
                .mode(mode)
                .geometry(computed.encodedPolyline())
                .distanceM(computed.distanceMeters())
                .durationS(computed.durationSeconds())
                .computedAt(clock.instant())
                .build();
        try {
            routeCacheRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            log.debug("Traseul ({}, {}, {}) există deja în cache.", listingId, placeId, mode, ex);
        }
    }
}
