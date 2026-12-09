package ro.rentalplatform.listing.service;

import ro.rentalplatform.listing.dto.ListingVerificationView;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Interfață izolată prin care modulul {@code verification} citește și actualizează starea proprietății (ISP). */
public interface ListingVerificationService {

    Optional<ListingVerificationView> findVerificationView(Long id);

    Map<Long, ListingVerificationView> findVerificationViews(Collection<Long> ids);

    List<ListingVerificationView> findVerificationViewsByLandlord(Long landlordId);

    boolean existsVerifiedCadastralOnOtherListing(String normalizedCadastral, Long excludeListingId);

    void markPropertyVerified(Long listingId, Instant verifiedAt, String cadastralNumber);

    void clearPropertyVerification(Long listingId);
}
