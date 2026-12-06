package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.ListingStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ModerationListingSummary(
        Long id,
        String title,
        Owner owner,
        String city,
        BigDecimal price,
        Currency currency,
        ListingStatus status,
        Instant createdAt
) {

    public record Owner(
            Long id,
            String firstName,
            String lastName,
            String email
    ) {
    }
}
