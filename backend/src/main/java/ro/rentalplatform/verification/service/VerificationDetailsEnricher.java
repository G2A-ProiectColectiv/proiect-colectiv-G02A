package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.listing.dto.ListingDetailsDto;
import ro.rentalplatform.listing.service.ListingDetailsEnricher;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.dto.VerificationBadgeDto;

import java.util.List;
import java.util.Map;

/** Completează badge-ul de verificare și starea identității proprietarului în detaliile anunțului (BADGE-01, BADGE-02). */
@Component
public class VerificationDetailsEnricher implements ListingDetailsEnricher {

    private final VerificationStatusProvider statusProvider;

    public VerificationDetailsEnricher(VerificationStatusProvider statusProvider) {
        this.statusProvider = statusProvider;
    }

    @Override
    public ListingDetailsDto enrich(ListingDetailsDto details) {
        if (details == null) {
            return null;
        }
        Map<Long, VerificationStatusProvider.ListingBadgeState> states =
                statusProvider.getListingBadgeStates(List.of(details.id()));
        VerificationStatusProvider.ListingBadgeState state = states.get(details.id());

        boolean identityVerified = state != null ? state.identityVerified() : details.owner().identityVerified();
        boolean propertyVerified = state != null && state.propertyVerified();
        boolean fullyVerified = identityVerified && propertyVerified;

        VerificationBadgeDto badge = new VerificationBadgeDto(
                identityVerified,
                propertyVerified,
                fullyVerified ? VerificationStatus.APPROVED : VerificationStatus.NOT_SUBMITTED,
                fullyVerified
                        ? "Identitatea proprietarului și proprietatea au fost verificate."
                        : (identityVerified ? "Identitatea proprietarului a fost verificată." : null),
                null,
                null
        );
        return details.withVerification(identityVerified, badge);
    }
}
