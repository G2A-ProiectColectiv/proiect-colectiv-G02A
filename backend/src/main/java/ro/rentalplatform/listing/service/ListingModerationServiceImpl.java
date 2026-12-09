package ro.rentalplatform.listing.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ModerationListingDetails;
import ro.rentalplatform.listing.dto.ModerationListingFilter;
import ro.rentalplatform.listing.dto.ModerationListingSummary;
import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.listing.event.ListingBlockedEvent;
import ro.rentalplatform.listing.event.ListingUnblockedEvent;
import ro.rentalplatform.listing.event.ListingsDeletedEvent;
import ro.rentalplatform.listing.mapper.ListingMapper;
import ro.rentalplatform.listing.repository.AdminListingSpecifications;
import ro.rentalplatform.listing.repository.ListingRepository;
import ro.rentalplatform.user.domain.User;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class ListingModerationServiceImpl implements ListingModerationService {

    private final ListingRepository listingRepository;
    private final ListingMapper listingMapper;
    private final AdminListingStatusPolicy statusPolicy;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public ListingModerationServiceImpl(ListingRepository listingRepository,
                                        ListingMapper listingMapper,
                                        AdminListingStatusPolicy statusPolicy,
                                        ApplicationEventPublisher eventPublisher,
                                        Clock clock) {
        this.listingRepository = listingRepository;
        this.listingMapper = listingMapper;
        this.statusPolicy = statusPolicy;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ModerationListingSummary> search(ModerationListingFilter filter, Pageable pageable) {
        Page<ModerationListingSummary> page = listingRepository
                .findAll(AdminListingSpecifications.fromFilter(filter), pageable)
                .map(ListingModerationServiceImpl::toSummary);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ModerationListingDetails getById(Long id) {
        Listing listing = findOrThrow(id);
        return toDetails(listing);
    }

    @Override
    @Transactional
    public void block(Long id, BlockReason reason, String comment, Long adminId) {
        Listing listing = findOrThrow(id);
        ensureTransitionAllowed(listing.getStatus(), ListingStatus.BLOCKED);

        String trimmedComment = blankToNull(comment);
        listing.setStatus(ListingStatus.BLOCKED);
        listing.setBlockReason(reason);
        listing.setBlockComment(trimmedComment);
        listing.setBlockedAt(Instant.now(clock));
        listing.setBlockedBy(adminId);
        Listing saved = listingRepository.save(listing);

        eventPublisher.publishEvent(new ListingBlockedEvent(
                saved.getId(),
                saved.getTitle(),
                saved.getLandlord().getId(),
                reason,
                trimmedComment
        ));
    }

    @Override
    @Transactional
    public void unblock(Long id, Long adminId) {
        Listing listing = findOrThrow(id);
        ensureTransitionAllowed(listing.getStatus(), ListingStatus.ACTIVE);

        listing.setStatus(ListingStatus.ACTIVE);
        listing.setBlockReason(null);
        listing.setBlockComment(null);
        listing.setBlockedAt(null);
        listing.setBlockedBy(null);
        Listing saved = listingRepository.save(listing);

        eventPublisher.publishEvent(new ListingUnblockedEvent(
                saved.getId(),
                saved.getTitle(),
                saved.getLandlord().getId()
        ));
        eventPublisher.publishEvent(
                new ListingActivatedEvent(saved.getId(), ListingActivatedEvent.Reason.REACTIVATED));
    }

    @Override
    @Transactional
    public void delete(Long id, BlockReason reason, Long adminId) {
        Listing listing = findOrThrow(id);
        ensureTransitionAllowed(listing.getStatus(), ListingStatus.DELETED);

        listing.setStatus(ListingStatus.DELETED);
        listing.setBlockReason(reason);
        listing.setBlockedBy(adminId);
        listing.setPropertyVerifiedAt(null);
        listing.setCadastralNumber(null);
        listing.getImages().clear();
        Listing saved = listingRepository.save(listing);

        eventPublisher.publishEvent(new ListingsDeletedEvent(List.of(saved.getId())));
    }

    private Listing findOrThrow(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));
    }

    private void ensureTransitionAllowed(ListingStatus from, ListingStatus to) {
        if (!statusPolicy.isAllowed(from, to)) {
            throw new ConflictException(
                    "Tranziția de status din " + from + " în " + to + " nu este permisă."
            );
        }
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static ModerationListingSummary toSummary(Listing listing) {
        User landlord = listing.getLandlord();
        return new ModerationListingSummary(
                listing.getId(),
                listing.getTitle(),
                new ModerationListingSummary.Owner(
                        landlord.getId(),
                        landlord.getFirstName(),
                        landlord.getLastName(),
                        landlord.getEmail()
                ),
                listing.getCity(),
                listing.getPrice(),
                listing.getCurrency(),
                listing.getStatus(),
                listing.getCreatedAt()
        );
    }

    private ModerationListingDetails toDetails(Listing listing) {
        User landlord = listing.getLandlord();
        return new ModerationListingDetails(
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
                new ModerationListingDetails.Owner(
                        landlord.getId(),
                        landlord.getFirstName(),
                        landlord.getLastName(),
                        landlord.getAvatarUrl(),
                        landlord.getPhone(),
                        landlord.getEmail()
                ),
                listing.getCreatedAt(),
                listing.getUpdatedAt(),
                listing.getBlockReason(),
                listing.getBlockComment(),
                listing.getBlockedAt()
        );
    }
}
