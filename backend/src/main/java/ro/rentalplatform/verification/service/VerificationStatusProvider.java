package ro.rentalplatform.verification.service;

import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationStatus;

import java.util.Collection;
import java.util.Map;

/**
 * Interfață de citire pentru badge-uri și chat, fără acces la documente sau cereri (ISP, etapa 2.6).
 */
public interface VerificationStatusProvider {

    boolean isIdentityVerified(Long userId);

    Map<Long, Boolean> areIdentitiesVerified(Collection<Long> userIds);

    Map<Long, PropertyStatus> getPropertyStatuses(Collection<Long> listingIds);

    Map<Long, ListingBadgeState> getListingBadgeStates(Collection<Long> listingIds);

    record PropertyStatus(
            boolean propertyVerified,
            VerificationStatus status,
            RejectionReason rejectionReason,
            String adminComment
    ) {
    }

    record ListingBadgeState(
            boolean identityVerified,
            boolean propertyVerified
    ) {
    }
}
