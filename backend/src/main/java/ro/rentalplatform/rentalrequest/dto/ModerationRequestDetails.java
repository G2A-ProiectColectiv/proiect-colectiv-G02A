package ro.rentalplatform.rentalrequest.dto;

import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ModerationRequestDetails(
        Long id,
        String title,
        String description,
        PropertyType desiredType,
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        Currency currency,
        String city,
        String area,
        Short rooms,
        LocalDate desiredFrom,
        RequestStatus status,
        String googleMapsUrl,
        Double centerLatitude,
        Double centerLongitude,
        BigDecimal radiusKm,
        Tenant tenant,
        Instant createdAt,
        Instant updatedAt,
        BlockReason blockReason,
        String blockComment,
        Instant blockedAt
) {

    public record Tenant(
            Long id,
            String firstName,
            String lastName,
            String avatarUrl,
            String phone,
            String email
    ) {
    }
}
