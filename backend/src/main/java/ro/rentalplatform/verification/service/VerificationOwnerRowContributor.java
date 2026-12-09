package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.service.OwnerListingRowContributor;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.dto.VerificationBadgeDto;

import java.util.List;
import java.util.Map;

/** Completează starea verificării și pasul următor în „Anunțurile mele” în lot (BADGE-04, BADGE-05). */
@Component
public class VerificationOwnerRowContributor implements OwnerListingRowContributor {

    private final VerificationStatusProvider statusProvider;

    public VerificationOwnerRowContributor(VerificationStatusProvider statusProvider) {
        this.statusProvider = statusProvider;
    }

    @Override
    public List<ListingSummaryDto> contribute(Long ownerId, List<ListingSummaryDto> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        boolean identityVerified = statusProvider.isIdentityVerified(ownerId);
        List<Long> listingIds = items.stream().map(ListingSummaryDto::id).toList();
        Map<Long, VerificationStatusProvider.PropertyStatus> propertyStatuses =
                statusProvider.getPropertyStatuses(listingIds);

        return items.stream()
                .map(item -> {
                    VerificationStatusProvider.PropertyStatus prop = propertyStatuses.get(item.id());
                    boolean propertyVerified = prop != null && prop.propertyVerified();
                    VerificationStatus status = prop != null ? prop.status() : VerificationStatus.NOT_SUBMITTED;
                    boolean verified = identityVerified && propertyVerified;

                    String revocationReason = resolveReason(status, prop);
                    String message = resolveMessage(identityVerified, propertyVerified, status);
                    String nextStep = resolveNextStep(identityVerified, propertyVerified, status);

                    VerificationBadgeDto badge = new VerificationBadgeDto(
                            identityVerified,
                            propertyVerified,
                            status,
                            message,
                            revocationReason,
                            nextStep
                    );
                    return item.withVerification(verified, badge);
                })
                .toList();
    }

    private static String resolveReason(VerificationStatus status,
                                        VerificationStatusProvider.PropertyStatus prop) {
        if (prop == null) {
            return null;
        }
        if (status == VerificationStatus.REVOKED) {
            return prop.adminComment();
        }
        if (status == VerificationStatus.REJECTED) {
            if (prop.rejectionReason() != null && prop.adminComment() != null) {
                return prop.rejectionReason().getLabel() + ": " + prop.adminComment();
            }
            if (prop.rejectionReason() != null) {
                return prop.rejectionReason().getLabel();
            }
            return prop.adminComment();
        }
        return null;
    }

    private static String resolveMessage(boolean identityVerified,
                                         boolean propertyVerified,
                                         VerificationStatus status) {
        if (identityVerified && propertyVerified) {
            return "Anunț verificat";
        }
        if (!identityVerified) {
            return "Identitate neverificată";
        }
        return switch (status) {
            case NOT_SUBMITTED -> "Proprietate neverificată";
            case PENDING -> "Verificare în așteptare";
            case APPROVED -> "Proprietate verificată";
            case REJECTED -> "Verificare respinsă";
            case REVOKED -> "Verificare retrasă";
        };
    }

    private static String resolveNextStep(boolean identityVerified,
                                          boolean propertyVerified,
                                          VerificationStatus status) {
        if (!identityVerified) {
            return "Verifică mai întâi identitatea.";
        }
        if (propertyVerified) {
            return "Nu sunt necesare alte acțiuni.";
        }
        return switch (status) {
            case NOT_SUBMITTED -> "Încarcă extrasul de carte funciară.";
            case PENDING -> "Așteaptă decizia administratorului.";
            case APPROVED -> "Nu sunt necesare alte acțiuni.";
            case REJECTED -> "Consultă motivul respingerii și retrimite extrasul de carte funciară.";
            case REVOKED -> "Consultă motivul retragerii și solicită o nouă verificare.";
        };
    }
}
