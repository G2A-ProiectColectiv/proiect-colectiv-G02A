package ro.rentalplatform.listing.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ListingVerificationView;
import ro.rentalplatform.listing.repository.ListingRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ListingVerificationServiceImpl implements ListingVerificationService {

    private final ListingRepository listingRepository;

    public ListingVerificationServiceImpl(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ListingVerificationView> findVerificationView(Long id) {
        return listingRepository.findById(id).map(ListingVerificationServiceImpl::toVerificationView);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ListingVerificationView> findVerificationViews(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return listingRepository.findAllWithLandlordByIdIn(ids).stream()
                .map(ListingVerificationServiceImpl::toVerificationView)
                .collect(Collectors.toMap(ListingVerificationView::id, Function.identity()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingVerificationView> findVerificationViewsByLandlord(Long landlordId) {
        return listingRepository.findByLandlordIdAndStatusNot(landlordId, ListingStatus.DELETED).stream()
                .map(ListingVerificationServiceImpl::toVerificationView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsVerifiedCadastralOnOtherListing(String normalizedCadastral, Long excludeListingId) {
        return listingRepository.existsVerifiedCadastralOnOtherListing(normalizedCadastral, excludeListingId);
    }

    @Override
    @Transactional
    public void markPropertyVerified(Long listingId, Instant verifiedAt, String cadastralNumber) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));
        listing.setPropertyVerifiedAt(verifiedAt);
        listing.setCadastralNumber(cadastralNumber);
        listingRepository.save(listing);
    }

    @Override
    @Transactional
    public void clearPropertyVerification(Long listingId) {
        listingRepository.findById(listingId).ifPresent(listing -> {
            listing.setPropertyVerifiedAt(null);
            listing.setCadastralNumber(null);
            listingRepository.save(listing);
        });
    }

    private static ListingVerificationView toVerificationView(Listing listing) {
        return new ListingVerificationView(
                listing.getId(),
                listing.getLandlord().getId(),
                listing.getTitle(),
                listing.getAddress(),
                listing.getCity(),
                listing.getType(),
                listing.getStatus(),
                listing.getPropertyVerifiedAt(),
                listing.getCadastralNumber(),
                listing.getLandlord().getIdentityVerifiedAt() != null
        );
    }
}
