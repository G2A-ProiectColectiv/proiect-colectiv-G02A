package ro.rentalplatform.admin.dto;

import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminRequestSummaryDto(
        Long id,
        String title,
        Tenant tenant,
        String city,
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        Currency currency,
        RequestStatus status,
        Instant createdAt,
        long openReports
) {

    public record Tenant(
            Long id,
            String firstName,
            String lastName,
            String email
    ) {
    }
}
