package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.service.ListingSummaryEnricher;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.dto.VerificationBadgeDto;

import java.util.List;
import java.util.Map;

/** Completează badge-ul de verificare pe cardurile de anunțuri dintr-un singur apel în lot (BADGE-01). */
@Component
public class VerificationListingEnricher implements ListingSummaryEnricher {

    private final VerificationStatusProvider statusProvider;

    public VerificationListingEnricher(VerificationStatusProvider statusProvider) {
        this.statusProvider = statusProvider;
    }

    @Override
    public List<ListingSummaryDto> enrich(List<ListingSummaryDto> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        List<Long> listingIds = items.stream().map(ListingSummaryDto::id).toList();
        Map<Long, VerificationStatusProvider.ListingBadgeState> states =
                statusProvider.getListingBadgeStates(listingIds);

        return items.stream()
                .map(item -> {
                    VerificationStatusProvider.ListingBadgeState state = states.get(item.id());
                    boolean identityVerified = state != null && state.identityVerified();
                    boolean propertyVerified = state != null && state.propertyVerified();
                    boolean verified = identityVerified && propertyVerified;
                    VerificationBadgeDto badge = verified
                            ? new VerificationBadgeDto(
                                    true,
                                    true,
                                    VerificationStatus.APPROVED,
                                    "Identitatea proprietarului și proprietatea au fost verificate.",
                                    null,
                                    null
                            )
                            : null;
                    return item.withVerification(verified, badge);
                })
                .toList();
    }
}
