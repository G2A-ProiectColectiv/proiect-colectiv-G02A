package ro.rentalplatform.listing.service;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ListingDetailsDto;
import ro.rentalplatform.listing.dto.ListingMapMarkerDto;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.mapper.ListingMapper;
import ro.rentalplatform.listing.repository.ListingRepository;
import ro.rentalplatform.listing.repository.ListingSpecifications;
import ro.rentalplatform.security.UserPrincipal;
import ro.rentalplatform.user.domain.User;
import ro.rentalplatform.user.domain.UserStatus;

import java.util.Collection;
import java.util.List;

@Service
public class ListingSearchServiceImpl implements ListingSearchService {

    private static final String NOT_AVAILABLE = "Anunțul nu mai este disponibil.";

    private final ListingRepository listingRepository;
    private final ListingMapper listingMapper;
    private final List<ListingSummaryEnricher> summaryEnrichers;
    private final List<ListingDetailsEnricher> detailsEnrichers;

    public ListingSearchServiceImpl(ListingRepository listingRepository,
                                    ListingMapper listingMapper,
                                    List<ListingSummaryEnricher> summaryEnrichers,
                                    List<ListingDetailsEnricher> detailsEnrichers) {
        this.listingRepository = listingRepository;
        this.listingMapper = listingMapper;
        this.summaryEnrichers = summaryEnrichers != null ? summaryEnrichers : List.of();
        this.detailsEnrichers = detailsEnrichers != null ? detailsEnrichers : List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ListingSummaryDto> search(ListingSearchCriteria criteria, Pageable pageable) {
        Specification<Listing> spec = ListingSpecifications.fromCriteria(criteria);
        Sort.Order verifiedOrder = pageable.getSort().getOrderFor("verified");
        Pageable effectivePageable = pageable;
        if (verifiedOrder != null) {
            spec = spec.and(orderByVerified(verifiedOrder.isDescending()));
            effectivePageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        }
        PageResponse<ListingSummaryDto> page = PageResponse.from(
                listingRepository.findAll(spec, effectivePageable).map(listingMapper::toSummaryDto)
        );
        return new PageResponse<>(
                enrichSummaries(page.items()),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean matches(ListingSearchCriteria criteria, Long listingId) {
        Specification<Listing> spec = ListingSpecifications.fromCriteria(criteria)
                .and(ListingSpecifications.hasId(listingId));
        return listingRepository.exists(spec);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingSummaryDto> findActiveByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        Specification<Listing> spec = ListingSpecifications.fromCriteria(null)
                .and(ListingSpecifications.hasIdIn(ids));
        List<ListingSummaryDto> summaries = listingRepository.findAll(spec).stream()
                .map(listingMapper::toSummaryDto)
                .toList();
        return enrichSummaries(summaries);
    }

    @Override
    @Transactional(readOnly = true)
    public long count(ListingSearchCriteria criteria) {
        return listingRepository.count(ListingSpecifications.fromCriteria(criteria));
    }

    @Override
    @Transactional(readOnly = true)
    public ListingDetailsDto getPublicDetails(Long id, boolean viewerAuthenticated) {
        Listing listing = listingRepository.findById(id)
                .filter(candidate -> candidate.getLandlord() != null
                        && candidate.getLandlord().getStatus() == UserStatus.ACTIVE)
                .filter(candidate -> canViewDetails(candidate, viewerAuthenticated))
                .orElseThrow(() -> new NotFoundException(NOT_AVAILABLE));

        return toDetailsDto(listing, viewerAuthenticated);
    }

    private boolean canViewDetails(Listing listing, boolean viewerAuthenticated) {
        if (listing.getStatus() == ListingStatus.ACTIVE) {
            return true;
        }
        if (listing.getStatus() != ListingStatus.BLOCKED || !viewerAuthenticated) {
            return false;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (isAdmin) {
            return true;
        }
        return auth.getPrincipal() instanceof UserPrincipal principal
                && listing.getLandlord() != null
                && principal.id().equals(listing.getLandlord().getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingMapMarkerDto> findForMap(ListingSearchCriteria criteria, BoundingBox bbox) {
        Specification<Listing> spec = ListingSpecifications.fromCriteria(criteria)
                .and(ListingSpecifications.inBoundingBox(bbox.south(), bbox.west(), bbox.north(), bbox.east()));

        Pageable limit = PageRequest.of(0, MAX_MAP_MARKERS, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return listingRepository.findAll(spec, limit).getContent().stream()
                .map(listingMapper::toMarkerDto)
                .toList();
    }

    private ListingDetailsDto toDetailsDto(Listing listing, boolean viewerAuthenticated) {
        User landlord = listing.getLandlord();
        ListingDetailsDto.Owner owner = new ListingDetailsDto.Owner(
                landlord.getId(),
                landlord.getFirstName(),
                landlord.getLastName(),
                landlord.getAvatarUrl(),
                viewerAuthenticated ? landlord.getPhone() : null,
                landlord.getIdentityVerifiedAt() != null
        );

        ListingDetailsDto dto = new ListingDetailsDto(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getType(),
                listing.getPrice(),
                listing.getCurrency(),
                listing.getRooms(),
                listing.getBathrooms(),
                listing.getAreaSqm(),
                listing.getAddress(),
                listing.getCity(),
                listingMapper.mapAmenities(listing.getAmenities()),
                listing.getAvailableFrom(),
                listing.getGoogleMapsUrl(),
                listing.getLatitude(),
                listing.getLongitude(),
                listing.getStatus(),
                listingMapper.mapImages(listing.getImages()),
                owner,
                listing.getCreatedAt(),
                listing.getUpdatedAt(),
                null
        );
        for (ListingDetailsEnricher enricher : detailsEnrichers) {
            dto = enricher.enrich(dto);
        }
        return dto;
    }

    private List<ListingSummaryDto> enrichSummaries(List<ListingSummaryDto> items) {
        List<ListingSummaryDto> enriched = items;
        for (ListingSummaryEnricher enricher : summaryEnrichers) {
            enriched = enricher.enrich(enriched);
        }
        return enriched;
    }

    private static Specification<Listing> orderByVerified(boolean descending) {
        return (root, query, cb) -> {
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Join<Listing, User> landlord = root.join("landlord");
                Expression<Integer> verifiedRank = cb.<Integer>selectCase()
                        .when(cb.and(
                                cb.isNotNull(root.get("propertyVerifiedAt")),
                                cb.isNotNull(landlord.get("identityVerifiedAt"))
                        ), 1)
                        .otherwise(0);
                Order primary = descending ? cb.desc(verifiedRank) : cb.asc(verifiedRank);
                query.orderBy(primary, cb.desc(root.get("createdAt")), cb.desc(root.get("id")));
            }
            return cb.conjunction();
        };
    }
}
