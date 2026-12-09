package ro.rentalplatform.zone.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.geo.config.PlaceCategoryRegistry;
import ro.rentalplatform.geo.dto.GeoAttributionDto;
import ro.rentalplatform.geo.provider.model.PlaceCategory;
import ro.rentalplatform.listing.dto.ListingZoneInfo;
import ro.rentalplatform.listing.service.ListingZoneService;
import ro.rentalplatform.zone.domain.NearbyPlace;
import ro.rentalplatform.zone.dto.CategoryPlacesDto;
import ro.rentalplatform.zone.dto.NearbyPlaceDto;
import ro.rentalplatform.zone.dto.NearbyPlacesDto;
import ro.rentalplatform.zone.dto.NearbyStatus;
import ro.rentalplatform.zone.mapper.NearbyPlaceMapper;
import ro.rentalplatform.zone.repository.NearbyPlaceRepository;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Citește facilitățile din baza de date, fără niciun apel către furnizori externi (ZONA-06, ZONA-07).
 */
@Service
public class NearbyPlacesServiceImpl implements NearbyPlacesService {

    private final ListingZoneService listingZoneService;
    private final NearbyPlaceRepository nearbyPlaceRepository;
    private final PlaceCategoryRegistry categoryRegistry;
    private final NearbyPlaceMapper nearbyPlaceMapper;

    public NearbyPlacesServiceImpl(
            ListingZoneService listingZoneService,
            NearbyPlaceRepository nearbyPlaceRepository,
            PlaceCategoryRegistry categoryRegistry,
            NearbyPlaceMapper nearbyPlaceMapper
    ) {
        this.listingZoneService = listingZoneService;
        this.nearbyPlaceRepository = nearbyPlaceRepository;
        this.categoryRegistry = categoryRegistry;
        this.nearbyPlaceMapper = nearbyPlaceMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public NearbyPlacesDto getNearbyPlaces(Long listingId) {
        ListingZoneInfo info = listingZoneService.findZoneInfo(listingId)
                .filter(ListingZoneInfo::active)
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));

        if (info.zoneComputedAt() == null) {
            if (info.zoneLastAttemptAt() != null) {
                return new NearbyPlacesDto(
                        NearbyStatus.UNAVAILABLE,
                        null,
                        info.zoneLastAttemptAt(),
                        List.of(),
                        GeoAttributionDto.defaults()
                );
            }
            return new NearbyPlacesDto(
                    NearbyStatus.COMPUTING,
                    null,
                    null,
                    List.of(),
                    GeoAttributionDto.defaults()
            );
        }

        List<NearbyPlace> stored = nearbyPlaceRepository
                .findByListingIdOrderByCategoryAscWalkMAscWalkSAscIdAsc(listingId);
        Map<PlaceCategory, List<NearbyPlaceDto>> byCategory = new EnumMap<>(PlaceCategory.class);
        for (NearbyPlace place : stored) {
            byCategory.computeIfAbsent(place.getCategory(), k -> new ArrayList<>())
                    .add(nearbyPlaceMapper.toDto(place));
        }

        List<CategoryPlacesDto> categories = categoryRegistry.getAllDefinitions().stream()
                .map(def -> new CategoryPlacesDto(
                        def.category(),
                        def.radiusM(),
                        List.copyOf(byCategory.getOrDefault(def.category(), List.of()))
                ))
                .toList();

        return new NearbyPlacesDto(
                NearbyStatus.READY,
                info.zoneComputedAt(),
                info.zoneLastAttemptAt(),
                categories,
                GeoAttributionDto.defaults()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NearbyPlaceDto> findPlaceForListing(Long listingId, Long placeId) {
        return nearbyPlaceRepository.findByIdAndListingId(placeId, listingId)
                .map(nearbyPlaceMapper::toDto);
    }
}
