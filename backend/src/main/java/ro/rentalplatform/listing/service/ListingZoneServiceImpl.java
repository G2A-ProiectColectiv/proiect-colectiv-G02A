package ro.rentalplatform.listing.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ListingZoneInfo;
import ro.rentalplatform.listing.repository.ListingRepository;
import ro.rentalplatform.user.domain.UserStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ListingZoneServiceImpl implements ListingZoneService {

    private final ListingRepository listingRepository;

    public ListingZoneServiceImpl(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ListingZoneInfo> findZoneInfo(Long listingId) {
        return listingRepository.findById(listingId).map(listing -> {
            boolean active = listing.getStatus() == ListingStatus.ACTIVE
                    && listing.getLandlord().getStatus() == UserStatus.ACTIVE;
            return new ListingZoneInfo(
                    listing.getId(),
                    listing.getLatitude(),
                    listing.getLongitude(),
                    active,
                    listing.getZoneComputedAt(),
                    listing.getZoneLastAttemptAt()
            );
        });
    }

    @Override
    @Transactional
    public void markZoneComputed(Long listingId, Instant computedAt) {
        listingRepository.findById(listingId).ifPresent(listing -> {
            listing.setZoneComputedAt(computedAt);
            listing.setZoneLastAttemptAt(computedAt);
            listingRepository.save(listing);
        });
    }

    @Override
    @Transactional
    public void markZoneAttemptFailed(Long listingId, Instant attemptedAt) {
        listingRepository.findById(listingId).ifPresent(listing -> {
            listing.setZoneLastAttemptAt(attemptedAt);
            listingRepository.save(listing);
        });
    }

    @Override
    @Transactional
    public void clearZoneComputed(Long listingId) {
        listingRepository.findById(listingId).ifPresent(listing -> {
            listing.setZoneComputedAt(null);
            listing.setZoneLastAttemptAt(null);
            listingRepository.save(listing);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findActiveIdsNeedingZoneRefresh(Instant staleBefore) {
        return listingRepository.findActiveIdsNeedingZoneRefresh(
                ListingStatus.ACTIVE,
                UserStatus.ACTIVE,
                staleBefore
        );
    }
}
