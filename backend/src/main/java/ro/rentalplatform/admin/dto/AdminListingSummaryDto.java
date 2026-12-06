package ro.rentalplatform.admin.dto;

import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminListingSummaryDto(
        Long id,
        String title,
        Owner owner,
        String city,
        BigDecimal price,
        Currency currency,
        ListingStatus status,
        Instant createdAt,
        long openReports
) {

    public record Owner(
            Long id,
            String firstName,
            String lastName,
            String email
    ) {
    }
}
